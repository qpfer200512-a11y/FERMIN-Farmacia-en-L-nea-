package com.delivery.farmacia.infrastructure.integration.entidad;

public record ConsultarDataEntidadResult(
        boolean ok,
        String nombres,
        String apellidos,
        String message,
        Object raw
) {
}

