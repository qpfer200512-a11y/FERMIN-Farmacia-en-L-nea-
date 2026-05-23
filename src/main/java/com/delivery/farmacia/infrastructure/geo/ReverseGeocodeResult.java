package com.delivery.farmacia.infrastructure.geo;

public record ReverseGeocodeResult(
        String calle,
        String numero,
        String distrito,
        String ciudad,
        String referencia,
        String displayName
) {
}

