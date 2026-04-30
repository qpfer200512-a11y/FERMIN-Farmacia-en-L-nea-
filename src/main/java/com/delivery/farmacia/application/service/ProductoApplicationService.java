package com.delivery.farmacia.application.service;

import com.delivery.farmacia.application.dto.command.RegistrarProductoCommand;
import com.delivery.farmacia.application.dto.response.ProductoResponse;
import com.delivery.farmacia.application.mapper.ProductoMapper;
import com.delivery.farmacia.application.port.in.BuscarProductoUseCase;
import com.delivery.farmacia.application.port.in.RegistrarProductoUseCase;
import com.delivery.farmacia.domain.exception.ProductoNotFoundException;
import com.delivery.farmacia.domain.exception.ProveedorNotFoundException;
import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.Proveedor;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.domain.repository.ProductoRepository;
import com.delivery.farmacia.domain.repository.ProveedorRepository;
import com.delivery.farmacia.shared.annotation.UseCase;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@UseCase
@Transactional
public class ProductoApplicationService
        implements RegistrarProductoUseCase, BuscarProductoUseCase {

    private static final Logger log = LoggerFactory.getLogger(ProductoApplicationService.class);

    private final ProductoRepository productoRepository;
    private final ProveedorRepository proveedorRepository;
    private final ProductoMapper productoMapper;

    public ProductoApplicationService(ProductoRepository productoRepository,
                                       ProveedorRepository proveedorRepository,
                                       ProductoMapper productoMapper) {
        this.productoRepository = productoRepository;
        this.proveedorRepository = proveedorRepository;
        this.productoMapper = productoMapper;
    }

    // ── RegistrarProductoUseCase ───────────────────────────────────────────

    @Override
    public ProductoResponse registrar(RegistrarProductoCommand command) {
        log.info("Registrando producto: {}", command.getNombre());

        // Validar que el proveedor existe
        Proveedor proveedor = proveedorRepository
                .findById(ProveedorId.of(command.getProveedorId()))
                .orElseThrow(() -> new ProveedorNotFoundException(command.getProveedorId()));

        // Validar unicidad de código de barras
        if (command.getCodigoBarras() != null &&
                productoRepository.existsByCodigoBarras(command.getCodigoBarras())) {
            throw new BusinessException(ErrorCode.PRODUCTO_YA_EXISTE,
                    "Ya existe un producto con el código de barras: " + command.getCodigoBarras());
        }

        // Crear la entidad de dominio
        Producto producto = Producto.crear(
                command.getNombre(),
                command.getDescripcion(),
                command.getCodigoBarras(),
                command.getCategoria(),
                Dinero.of(command.getPrecio()),
                command.getStockInicial(),
                command.getStockMinimo(),
                command.getFechaVencimiento(),
                command.getLaboratorio(),
                command.getPrincipioActivo(),
                command.isRequiereReceta(),
                ProveedorId.of(command.getProveedorId())
        );

        Producto guardado = productoRepository.save(producto);
        log.info("Producto registrado con ID: {}", guardado.getId());

        return productoMapper.toResponse(guardado, proveedor);
    }

    // ── BuscarProductoUseCase ─────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse buscarPorId(UUID id) {
        Producto producto = productoRepository.findById(ProductoId.of(id))
                .orElseThrow(() -> new ProductoNotFoundException(id));

        Proveedor proveedor = proveedorRepository
                .findById(producto.getProveedorId())
                .orElse(null);

        return productoMapper.toResponse(producto, proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public ProductoResponse buscarPorCodigoBarras(String codigoBarras) {
        Producto producto = productoRepository.findByCodigoBarras(codigoBarras)
                .orElseThrow(() -> new ProductoNotFoundException(codigoBarras));

        Proveedor proveedor = proveedorRepository
                .findById(producto.getProveedorId())
                .orElse(null);

        return productoMapper.toResponse(producto, proveedor);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarTodos() {
        return productoRepository.findAll().stream()
                .map(p -> productoMapper.toResponse(p,
                        proveedorRepository.findById(p.getProveedorId()).orElse(null)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarActivos() {
        return productoRepository.findActivos().stream()
                .map(p -> productoMapper.toResponse(p,
                        proveedorRepository.findById(p.getProveedorId()).orElse(null)))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarConStockBajo() {
        return productoRepository.findConStockBajo().stream()
                .map(p -> productoMapper.toResponse(p, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> listarProximosAVencer(int dias) {
        return productoRepository.findProximosAVencer(dias).stream()
                .map(p -> productoMapper.toResponse(p, null))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProductoResponse> buscarPorNombre(String nombre) {
        return productoRepository.buscarPorNombre(nombre).stream()
                .map(p -> productoMapper.toResponse(p, null))
                .toList();
    }
}
