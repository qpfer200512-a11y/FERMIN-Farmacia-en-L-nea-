package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;
import java.util.regex.Pattern;

public record Telefono(String value) {

    private static final Pattern TELEFONO_PATTERN =
            Pattern.compile("^[+]?[0-9]{9,15}$");

    public Telefono {
        Objects.requireNonNull(value, "El teléfono no puede ser nulo");
        String digitsOnly = value.replaceAll("[\\s\\-()]", "");
        if (!TELEFONO_PATTERN.matcher(digitsOnly).matches()) {
            throw new IllegalArgumentException("Formato de teléfono inválido: " + value);
        }
        value = digitsOnly;
    }

    public static Telefono of(String value) {
        return new Telefono(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
