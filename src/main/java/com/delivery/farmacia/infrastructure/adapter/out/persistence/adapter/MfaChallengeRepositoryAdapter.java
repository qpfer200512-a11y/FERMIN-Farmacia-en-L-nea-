package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.MfaChallenge;
import com.delivery.farmacia.domain.repository.MfaChallengeRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.MfaChallengeJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.UsuarioJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.MfaChallengeJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.util.Optional;
import java.util.UUID;

@Adapter
public class MfaChallengeRepositoryAdapter implements MfaChallengeRepository {

    private final MfaChallengeJpaRepository mfaChallengeJpaRepository;
    private final UsuarioJpaRepository usuarioJpaRepository;
    private final MfaChallengeJpaMapper mapper;

    public MfaChallengeRepositoryAdapter(
            MfaChallengeJpaRepository mfaChallengeJpaRepository,
            UsuarioJpaRepository usuarioJpaRepository,
            MfaChallengeJpaMapper mapper
    ) {
        this.mfaChallengeJpaRepository = mfaChallengeJpaRepository;
        this.usuarioJpaRepository = usuarioJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public MfaChallenge save(MfaChallenge challenge) {
        var userEntity = usuarioJpaRepository.findById(challenge.usuarioId().value()).orElseThrow();
        var entity = mapper.toJpaEntity(challenge, userEntity);
        var saved = mfaChallengeJpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<MfaChallenge> findById(UUID id) {
        return mfaChallengeJpaRepository.findById(id).map(mapper::toDomainModel);
    }

    @Override
    public void markUsed(UUID id) {
        mfaChallengeJpaRepository.findById(id).ifPresent(entity -> {
            entity.setUsed(true);
            mfaChallengeJpaRepository.save(entity);
        });
    }
}

