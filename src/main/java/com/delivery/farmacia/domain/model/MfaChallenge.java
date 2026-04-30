package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

public record MfaChallenge(
        UUID id,
        UsuarioId usuarioId,
        String codeHash,
        LocalDateTime expiresAt,
        boolean used,
        LocalDateTime createdAt
) {
    public MfaChallenge {
        Objects.requireNonNull(id, "MfaChallenge id requerido");
        Objects.requireNonNull(usuarioId, "UsuarioId requerido");
        Objects.requireNonNull(codeHash, "Code hash requerido");
        Objects.requireNonNull(expiresAt, "ExpiresAt requerido");
        Objects.requireNonNull(createdAt, "CreatedAt requerido");
    }
}

