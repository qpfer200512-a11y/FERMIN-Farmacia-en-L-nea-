package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository;

import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.RolJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface RolJpaRepository extends JpaRepository<RolJpaEntity, UUID> {
    Optional<RolJpaEntity> findByName(String name);

    boolean existsByName(String name);
}

