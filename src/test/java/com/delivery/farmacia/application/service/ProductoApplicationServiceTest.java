package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.RegistrarProductoCommand;
import com.delivery.farmacia.application.dto.response.ProductoResponse;
import com.delivery.farmacia.application.mapper.ProductoMapper;
import com.delivery.farmacia.domain.exception.ProductoNotFoundException;
import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.Proveedor;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.domain.repository.ProductoRepository;
import com.delivery.farmacia.domain.repository.ProveedorRepository;
import com.delivery.farmacia.shared.exception.BusinessException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductoApplicationService - Pruebas unitarias")
class ProductoApplicationServiceTest {

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private ProveedorRepository proveedorRepository;

    @Mock
    private ProductoMapper productoMapper;

    @InjectMocks
    private ProductoApplicationService service;

    private UUID proveedorId;
    private Proveedor proveedorMock;
    private RegistrarProductoCommand command;

    @BeforeEach
    void setUp() {
        proveedorId = UUID.randomUUID();

        proveedorMock = Proveedor.crear(
                "Laboratorios Lima S.A.C.", "20123456781",
                Email.of("ventas@lablima.com"),
                Telefono.of("014441234"),
                null, "Jorge Quispe"
        );

        command = new RegistrarProductoCommand();
        command.setNombre("Paracetamol 500mg");
        command.setDescripcion("Analgésico");
        command.setCodigoBarras("7751234560001");
        command.setCategoria(CategoriaProducto.MEDICAMENTO_GENERICO);
        command.setPrecio(new BigDecimal("8.50"));
        command.setStockInicial(100);
        command.setStockMinimo(10);
        command.setFechaVencimiento(LocalDate.now().plusMonths(12));
        command.setLaboratorio("Laboratorios Lima");
        command.setPrincipioActivo("Paracetamol");
        command.setRequiereReceta(false);
        command.setProveedorId(proveedorId);
    }

    @Test
    @DisplayName("Debe registrar un producto correctamente")
    void debeRegistrarProductoCorrectamente() {
        when(proveedorRepository.findById(any(ProveedorId.class)))
                .thenReturn(Optional.of(proveedorMock));
        when(productoRepository.existsByCodigoBarras(anyString()))
                .thenReturn(false);
        when(productoRepository.save(any(Producto.class)))
                .thenAnswer(inv -> inv.getArgument(0));
        when(productoMapper.toResponse(any(Producto.class), any(Proveedor.class)))
                .thenReturn(ProductoResponse.builder()
                        .nombre("Paracetamol 500mg")
                        .precio(new BigDecimal("8.50"))
                        .build());

        ProductoResponse response = service.registrar(command);

        assertThat(response).isNotNull();
        assertThat(response.getNombre()).isEqualTo("Paracetamol 500mg");
        verify(productoRepository).save(any(Producto.class));
    }

    @Test
    @DisplayName("Debe fallar si el código de barras ya existe")
    void debeFallarSiCodigoBarrasYaExiste() {
        when(proveedorRepository.findById(any(ProveedorId.class)))
                .thenReturn(Optional.of(proveedorMock));
        when(productoRepository.existsByCodigoBarras("7751234560001"))
                .thenReturn(true);

        assertThatThrownBy(() -> service.registrar(command))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("código de barras");

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe fallar si el proveedor no existe")
    void debeFallarSiProveedorNoExiste() {
        when(proveedorRepository.findById(any(ProveedorId.class)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(command))
                .isInstanceOf(Exception.class);

        verify(productoRepository, never()).save(any());
    }

    @Test
    @DisplayName("Debe lanzar excepción cuando el producto no existe al buscar por ID")
    void debeLanzarExcepcionCuandoProductoNoExistePorId() {
        UUID id = UUID.randomUUID();
        when(productoRepository.findById(any(ProductoId.class)))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.buscarPorId(id))
                .isInstanceOf(ProductoNotFoundException.class);
    }
}
