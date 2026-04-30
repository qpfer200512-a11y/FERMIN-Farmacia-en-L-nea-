package com.delivery.farmacia.domain.exception;

import java.util.UUID;

public class PedidoNotFoundException extends DomainException {
    public PedidoNotFoundException(UUID id) {
        super("Pedido no encontrado con ID: " + id);
    }
}
