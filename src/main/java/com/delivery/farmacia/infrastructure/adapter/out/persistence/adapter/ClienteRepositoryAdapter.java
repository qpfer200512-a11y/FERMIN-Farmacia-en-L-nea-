package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.valueobjects.ClienteId;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.repository.ClienteRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.ClienteJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.ClienteJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.util.List;
import java.util.Optional;

@Adapter
public class ClienteRepositoryAdapter implements ClienteRepository {

    private final ClienteJpaRepository jpaRepository;
    private final ClienteJpaMapper mapper;

    public ClienteRepositoryAdapter(ClienteJpaRepository jpaRepository,
                                     ClienteJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper        = mapper;
    }

    @Override
    public Cliente save(Cliente cliente) {
        var entity = mapper.toJpaEntity(cliente);
        var saved  = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Cliente> findById(ClienteId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomainModel);
    }

    @Override
    public Optional<Cliente> findByEmail(Email email) {
        return jpaRepository.findByEmail(email.value()).map(mapper::toDomainModel);
    }

    @Override
    public List<Cliente> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Cliente> findActivos() {
        return jpaRepository.findByActivoTrue().stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public void delete(ClienteId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public boolean existsByEmail(Email email) {
        return jpaRepository.existsByEmail(email.value());
    }
}
