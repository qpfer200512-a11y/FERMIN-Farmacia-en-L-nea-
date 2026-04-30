package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record ProveedorId(UUID value) {

    public ProveedorId {
        Objects.requireNonNull(value, "ProveedorId no puede ser nulo");
    }

    public static ProveedorId generate() {
        return new ProveedorId(UUID.randomUUID());
    }

    public static ProveedorId of(UUID value) {
        return new ProveedorId(value);
    }

    public static ProveedorId of(String value) {
        return new ProveedorId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
