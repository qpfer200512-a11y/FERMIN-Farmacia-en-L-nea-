package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.Pedido;
import com.delivery.farmacia.domain.model.valueobjects.ClienteId;
import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;
import com.delivery.farmacia.domain.model.valueobjects.PedidoId;
import com.delivery.farmacia.domain.repository.PedidoRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.PedidoJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.PedidoJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Adapter
public class PedidoRepositoryAdapter implements PedidoRepository {

    private final PedidoJpaRepository jpaRepository;
    private final PedidoJpaMapper mapper;

    public PedidoRepositoryAdapter(PedidoJpaRepository jpaRepository,
                                    PedidoJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper        = mapper;
    }

    @Override
    public Pedido save(Pedido pedido) {
        var entity = mapper.toJpaEntity(pedido);
        var saved  = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Pedido> findById(PedidoId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomainModel);
    }

    @Override
    public List<Pedido> findByClienteId(ClienteId clienteId) {
        return jpaRepository.findByClienteId(clienteId.value()).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Pedido> findByEstado(EstadoPedido estado) {
        return jpaRepository.findByEstado(estado).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Pedido> findByClienteIdAndEstado(ClienteId clienteId, EstadoPedido estado) {
        return jpaRepository.findByClienteIdAndEstado(clienteId.value(), estado).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Pedido> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Pedido> findByFechaCreacionBetween(LocalDateTime desde, LocalDateTime hasta) {
        return jpaRepository.findByFechaCreacionBetween(desde, hasta).stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public void delete(PedidoId id) {
        jpaRepository.deleteById(id.value());
    }
}
