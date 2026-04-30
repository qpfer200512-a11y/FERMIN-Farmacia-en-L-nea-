package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository;

import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.MfaChallengeJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface MfaChallengeJpaRepository extends JpaRepository<MfaChallengeJpaEntity, UUID> {}

