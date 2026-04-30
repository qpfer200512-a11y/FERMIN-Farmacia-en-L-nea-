package com.delivery.farmacia.application.mapper;

import com.delivery.farmacia.application.dto.response.ProductoResponse;
import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.Proveedor;
import org.springframework.stereotype.Component;

@Component
public class ProductoMapper {

    public ProductoResponse toResponse(Producto producto, Proveedor proveedor) {
        return ProductoResponse.builder()
                .id(producto.getId().value())
                .nombre(producto.getNombre())
                .descripcion(producto.getDescripcion())
                .codigoBarras(producto.getCodigoBarras())
                .categoria(producto.getCategoria())
                .precio(producto.getPrecio().valor())
                .stockActual(producto.getStockActual())
                .stockMinimo(producto.getStockMinimo())
                .stockBajo(producto.tieneStockBajo())
                .fechaVencimiento(producto.getFechaVencimiento())
                .vencido(producto.estaVencido())
                .laboratorio(producto.getLaboratorio())
                .principioActivo(producto.getPrincipioActivo())
                .requiereReceta(producto.isRequiereReceta())
                .activo(producto.isActivo())
                .proveedorId(producto.getProveedorId().value())
                .nombreProveedor(proveedor != null ? proveedor.getRazonSocial() : null)
                .build();
    }
}
