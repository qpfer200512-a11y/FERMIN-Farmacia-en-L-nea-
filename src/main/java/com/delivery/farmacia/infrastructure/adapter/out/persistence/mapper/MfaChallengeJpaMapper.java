package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.MfaChallenge;
import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.MfaChallengeJpaEntity;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.UsuarioJpaEntity;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class MfaChallengeJpaMapper {

    public MfaChallengeJpaEntity toJpaEntity(MfaChallenge challenge, UsuarioJpaEntity userEntity) {
        MfaChallengeJpaEntity entity = new MfaChallengeJpaEntity();
        entity.setId(challenge.id());
        entity.setUser(userEntity);
        entity.setCodeHash(challenge.codeHash());
        entity.setExpiresAt(challenge.expiresAt());
        entity.setUsed(challenge.used());
        entity.setCreatedAt(challenge.createdAt());
        return entity;
    }

    public MfaChallenge toDomainModel(MfaChallengeJpaEntity entity) {
        LocalDateTime createdAt = entity.getCreatedAt() != null ? entity.getCreatedAt() : LocalDateTime.now();
        return new MfaChallenge(
                entity.getId(),
                UsuarioId.of(entity.getUser().getId()),
                entity.getCodeHash(),
                entity.getExpiresAt(),
                entity.isUsed(),
                createdAt
        );
    }
}

