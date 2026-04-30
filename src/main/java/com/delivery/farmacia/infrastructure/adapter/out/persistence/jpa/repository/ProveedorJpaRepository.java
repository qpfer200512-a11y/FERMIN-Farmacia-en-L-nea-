package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository;

import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.ProveedorJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface ProveedorJpaRepository extends JpaRepository<ProveedorJpaEntity, UUID> {

    Optional<ProveedorJpaEntity> findByRuc(String ruc);

    List<ProveedorJpaEntity> findByActivoTrue();

    boolean existsByRuc(String ruc);
}
