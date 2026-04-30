package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record UsuarioId(UUID value) {
    public UsuarioId {
        Objects.requireNonNull(value, "UsuarioId no puede ser nulo");
    }

    public static UsuarioId generate() {
        return new UsuarioId(UUID.randomUUID());
    }

    public static UsuarioId of(UUID value) {
        return new UsuarioId(value);
    }

    public static UsuarioId of(String value) {
        return new UsuarioId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

