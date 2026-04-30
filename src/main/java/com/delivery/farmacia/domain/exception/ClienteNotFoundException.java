package com.delivery.farmacia.domain.exception;

import java.util.UUID;

public class ClienteNotFoundException extends DomainException {
    public ClienteNotFoundException(UUID id) {
        super("Cliente no encontrado con ID: " + id);
    }
    public ClienteNotFoundException(String email) {
        super("Cliente no encontrado con email: " + email);
    }
}
