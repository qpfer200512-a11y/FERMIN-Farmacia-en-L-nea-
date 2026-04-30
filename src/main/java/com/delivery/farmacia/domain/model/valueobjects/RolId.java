package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record RolId(UUID value) {
    public RolId {
        Objects.requireNonNull(value, "RolId no puede ser nulo");
    }

    public static RolId generate() {
        return new RolId(UUID.randomUUID());
    }

    public static RolId of(UUID value) {
        return new RolId(value);
    }

    public static RolId of(String value) {
        return new RolId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}

