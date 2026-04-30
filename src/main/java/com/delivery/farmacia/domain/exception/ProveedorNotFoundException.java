package com.delivery.farmacia.domain.exception;

import java.util.UUID;

public class ProveedorNotFoundException extends DomainException {
    public ProveedorNotFoundException(UUID id) {
        super("Proveedor no encontrado con ID: " + id);
    }
    public ProveedorNotFoundException(String ruc) {
        super("Proveedor no encontrado con RUC: " + ruc);
    }
}
