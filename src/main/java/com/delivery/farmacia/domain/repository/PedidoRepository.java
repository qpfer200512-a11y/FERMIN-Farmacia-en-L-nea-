package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.Pedido;
import com.delivery.farmacia.domain.model.valueobjects.ClienteId;
import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;
import com.delivery.farmacia.domain.model.valueobjects.PedidoId;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface PedidoRepository {

    Pedido save(Pedido pedido);

    Optional<Pedido> findById(PedidoId id);

    List<Pedido> findByClienteId(ClienteId clienteId);

    List<Pedido> findByEstado(EstadoPedido estado);

    List<Pedido> findByClienteIdAndEstado(ClienteId clienteId, EstadoPedido estado);

    List<Pedido> findAll();

    List<Pedido> findByFechaCreacionBetween(LocalDateTime desde, LocalDateTime hasta);

    void delete(PedidoId id);
}
