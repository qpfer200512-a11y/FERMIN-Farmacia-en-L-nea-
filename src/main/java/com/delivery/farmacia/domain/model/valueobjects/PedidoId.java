package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record PedidoId(UUID value) {

    public PedidoId {
        Objects.requireNonNull(value, "PedidoId no puede ser nulo");
    }

    public static PedidoId generate() {
        return new PedidoId(UUID.randomUUID());
    }

    public static PedidoId of(UUID value) {
        return new PedidoId(value);
    }

    public static PedidoId of(String value) {
        return new PedidoId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
