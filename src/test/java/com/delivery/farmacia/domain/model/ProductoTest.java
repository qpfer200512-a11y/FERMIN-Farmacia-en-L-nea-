package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.*;

@DisplayName("Producto - Pruebas de dominio")
class ProductoTest {

    private Producto producto;

    @BeforeEach
    void setUp() {
        producto = Producto.crear(
                "Paracetamol 500mg",
                "Analgésico y antipirético",
                "7751234560001",
                CategoriaProducto.MEDICAMENTO_GENERICO,
                Dinero.of(8.50),
                100, 10,
                LocalDate.now().plusMonths(12),
                "Laboratorios Lima",
                "Paracetamol",
                false,
                ProveedorId.generate()
        );
    }

    @Nested
    @DisplayName("Reducir stock")
    class ReducirStock {

        @Test
        @DisplayName("Debe reducir el stock correctamente")
        void debeReducirStockCorrectamente() {
            producto.reducirStock(10);
            assertThat(producto.getStockActual()).isEqualTo(90);
        }

        @Test
        @DisplayName("Debe lanzar excepción si el stock es insuficiente")
        void debeLanzarExcepcionSiStockInsuficiente() {
            assertThatThrownBy(() -> producto.reducirStock(200))
                    .isInstanceOf(BusinessException.class)
                    .hasMessageContaining("Stock insuficiente");
        }

        @Test
        @DisplayName("Debe lanzar excepción si la cantidad es cero o negativa")
        void debeLanzarExcepcionSiCantidadInvalida() {
            assertThatThrownBy(() -> producto.reducirStock(0))
                    .isInstanceOf(IllegalArgumentException.class);
        }
    }

    @Nested
    @DisplayName("Reponer stock")
    class ReponerStock {

        @Test
        @DisplayName("Debe aumentar el stock correctamente")
        void debeAumentarStockCorrectamente() {
            producto.reponerStock(50);
            assertThat(producto.getStockActual()).isEqualTo(150);
        }
    }

    @Nested
    @DisplayName("Stock bajo")
    class StockBajo {

        @Test
        @DisplayName("Debe detectar stock bajo correctamente")
        void debeDetectarStockBajo() {
            Producto productoStockBajo = Producto.crear(
                    "Test", null, null,
                    CategoriaProducto.OTRO,
                    Dinero.of(1.0), 5, 10,
                    null, null, null, false, ProveedorId.generate()
            );
            assertThat(productoStockBajo.tieneStockBajo()).isTrue();
        }

        @Test
        @DisplayName("No debe detectar stock bajo cuando hay suficiente stock")
        void noDebeDetectarStockBajoCuandoHaySuficiente() {
            assertThat(producto.tieneStockBajo()).isFalse();
        }
    }

    @Nested
    @DisplayName("Vencimiento")
    class Vencimiento {

        @Test
        @DisplayName("Debe detectar producto vencido")
        void debeDetectarProductoVencido() {
            Producto vencido = Producto.crear(
                    "Vencido", null, null,
                    CategoriaProducto.OTRO,
                    Dinero.of(1.0), 10, 5,
                    LocalDate.now().minusDays(1),
                    null, null, false, ProveedorId.generate()
            );
            assertThat(vencido.estaVencido()).isTrue();
        }

        @Test
        @DisplayName("No debe lanzar error al reducir stock si no está vencido")
        void noDebeEstarVencidoConFechaFutura() {
            assertThat(producto.estaVencido()).isFalse();
        }

        @Test
        @DisplayName("No se puede vender un producto vencido")
        void noSePuedeVenderProductoVencido() {
            Producto vencido = Producto.crear(
                    "Vencido", null, null,
                    CategoriaProducto.OTRO,
                    Dinero.of(1.0), 50, 5,
                    LocalDate.now().minusDays(1),
                    null, null, false, ProveedorId.generate()
            );
            assertThatThrownBy(() -> vencido.reducirStock(5))
                    .isInstanceOf(BusinessException.class)
                    .extracting(e -> ((BusinessException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PRODUCTO_VENCIDO);
        }
    }

    @Nested
    @DisplayName("Estado activo")
    class EstadoActivo {

        @Test
        @DisplayName("No se puede vender un producto inactivo")
        void noSePuedeVenderProductoInactivo() {
            producto.desactivar();
            assertThatThrownBy(() -> producto.reducirStock(5))
                    .isInstanceOf(BusinessException.class)
                    .extracting(e -> ((BusinessException) e).getErrorCode())
                    .isEqualTo(ErrorCode.PRODUCTO_INACTIVO);
        }

        @Test
        @DisplayName("Se puede vender después de reactivar")
        void sePuedeVenderDespuesDeReactivar() {
            producto.desactivar();
            producto.activar();
            assertThatNoException().isThrownBy(() -> producto.reducirStock(5));
        }
    }
}
