package com.delivery.farmacia.domain.model.valueobjects;

import java.util.Objects;

public record Direccion(
        String calle,
        String numero,
        String distrito,
        String ciudad,
        String referencia
) {

    public Direccion {
        Objects.requireNonNull(calle,    "La calle no puede ser nula");
        Objects.requireNonNull(distrito, "El distrito no puede ser nulo");
        Objects.requireNonNull(ciudad,   "La ciudad no puede ser nula");

        if (calle.isBlank())    throw new IllegalArgumentException("La calle no puede estar vacía");
        if (distrito.isBlank()) throw new IllegalArgumentException("El distrito no puede estar vacío");
        if (ciudad.isBlank())   throw new IllegalArgumentException("La ciudad no puede estar vacía");
    }

    public static Direccion of(String calle, String numero,
                                String distrito, String ciudad, String referencia) {
        return new Direccion(calle, numero, distrito, ciudad, referencia);
    }

    public String direccionCompleta() {
        StringBuilder sb = new StringBuilder();
        sb.append(calle);
        if (numero != null && !numero.isBlank()) sb.append(" ").append(numero);
        sb.append(", ").append(distrito);
        sb.append(", ").append(ciudad);
        if (referencia != null && !referencia.isBlank()) {
            sb.append(" (Ref: ").append(referencia).append(")");
        }
        return sb.toString();
    }

    @Override
    public String toString() {
        return direccionCompleta();
    }
}
