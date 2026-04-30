package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository;

import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.PedidoJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Repository
public interface PedidoJpaRepository extends JpaRepository<PedidoJpaEntity, UUID> {

    List<PedidoJpaEntity> findByClienteId(UUID clienteId);

    List<PedidoJpaEntity> findByEstado(EstadoPedido estado);

    List<PedidoJpaEntity> findByClienteIdAndEstado(UUID clienteId, EstadoPedido estado);

    List<PedidoJpaEntity> findByFechaCreacionBetween(LocalDateTime desde, LocalDateTime hasta);
}
