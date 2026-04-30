package com.delivery.farmacia.domain.exception;

import java.util.UUID;

public class ProductoNotFoundException extends DomainException {
    public ProductoNotFoundException(UUID id) {
        super("Producto no encontrado con ID: " + id);
    }
    public ProductoNotFoundException(String codigoBarras) {
        super("Producto no encontrado con código de barras: " + codigoBarras);
    }
}
