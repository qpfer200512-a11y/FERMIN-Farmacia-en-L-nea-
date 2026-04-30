package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository;

import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.ClienteJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ClienteJpaRepository extends JpaRepository<ClienteJpaEntity, UUID> {

    Optional<ClienteJpaEntity> findByEmail(String email);

    List<ClienteJpaEntity> findByActivoTrue();

    boolean existsByEmail(String email);
}
