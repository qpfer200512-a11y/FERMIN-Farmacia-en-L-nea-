package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.ProductoJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ProductoJpaMapper {

    public ProductoJpaEntity toJpaEntity(Producto producto) {
        ProductoJpaEntity entity = new ProductoJpaEntity();
        entity.setId(producto.getId().value());
        entity.setNombre(producto.getNombre());
        entity.setDescripcion(producto.getDescripcion());
        entity.setCodigoBarras(producto.getCodigoBarras());
        entity.setCategoria(producto.getCategoria());
        entity.setPrecio(producto.getPrecio().valor());
        entity.setStockActual(producto.getStockActual());
        entity.setStockMinimo(producto.getStockMinimo());
        entity.setFechaVencimiento(producto.getFechaVencimiento());
        entity.setLaboratorio(producto.getLaboratorio());
        entity.setPrincipioActivo(producto.getPrincipioActivo());
        entity.setRequiereReceta(producto.isRequiereReceta());
        entity.setActivo(producto.isActivo());
        entity.setProveedorId(producto.getProveedorId().value());
        return entity;
    }

    public Producto toDomainModel(ProductoJpaEntity entity) {
        return new Producto(
                ProductoId.of(entity.getId()),
                entity.getNombre(),
                entity.getDescripcion(),
                entity.getCodigoBarras(),
                entity.getCategoria(),
                Dinero.of(entity.getPrecio()),
                entity.getStockActual(),
                entity.getStockMinimo(),
                entity.getFechaVencimiento(),
                entity.getLaboratorio(),
                entity.getPrincipioActivo(),
                entity.isRequiereReceta(),
                entity.isActivo(),
                ProveedorId.of(entity.getProveedorId())
        );
    }
}
