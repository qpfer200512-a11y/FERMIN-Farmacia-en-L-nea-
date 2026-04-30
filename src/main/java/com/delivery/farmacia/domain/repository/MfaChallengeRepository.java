package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.MfaChallenge;

import java.util.Optional;
import java.util.UUID;

public interface MfaChallengeRepository {
    MfaChallenge save(MfaChallenge challenge);

    Optional<MfaChallenge> findById(UUID id);

    void markUsed(UUID id);
}

