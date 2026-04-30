package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record ProductoId(UUID value) {

    public ProductoId {
        Objects.requireNonNull(value, "ProductoId no puede ser nulo");
    }

    public static ProductoId generate() {
        return new ProductoId(UUID.randomUUID());
    }

    public static ProductoId of(UUID value) {
        return new ProductoId(value);
    }

    public static ProductoId of(String value) {
        return new ProductoId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
