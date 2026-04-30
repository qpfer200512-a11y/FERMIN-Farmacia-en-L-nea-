package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.UUID;

public record ClienteId(UUID value) {

    public ClienteId {
        Objects.requireNonNull(value, "ClienteId no puede ser nulo");
    }

    public static ClienteId generate() {
        return new ClienteId(UUID.randomUUID());
    }

    public static ClienteId of(UUID value) {
        return new ClienteId(value);
    }

    public static ClienteId of(String value) {
        return new ClienteId(UUID.fromString(value));
    }

    @Override
    public String toString() {
        return value.toString();
    }
}
