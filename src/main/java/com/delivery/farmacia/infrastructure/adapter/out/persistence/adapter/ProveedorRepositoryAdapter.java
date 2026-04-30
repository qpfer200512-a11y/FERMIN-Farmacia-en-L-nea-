package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.Proveedor;
import com.delivery.farmacia.domain.model.valueobjects.ProveedorId;
import com.delivery.farmacia.domain.repository.ProveedorRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.ProveedorJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.ProveedorJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.util.List;
import java.util.Optional;

@Adapter
public class ProveedorRepositoryAdapter implements ProveedorRepository {

    private final ProveedorJpaRepository jpaRepository;
    private final ProveedorJpaMapper mapper;

    public ProveedorRepositoryAdapter(ProveedorJpaRepository jpaRepository,
                                       ProveedorJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper        = mapper;
    }

    @Override
    public Proveedor save(Proveedor proveedor) {
        var entity = mapper.toJpaEntity(proveedor);
        var saved  = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Proveedor> findById(ProveedorId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomainModel);
    }

    @Override
    public Optional<Proveedor> findByRuc(String ruc) {
        return jpaRepository.findByRuc(ruc).map(mapper::toDomainModel);
    }

    @Override
    public List<Proveedor> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomainModel).toList();
    }

    @Override
    public List<Proveedor> findActivos() {
        return jpaRepository.findByActivoTrue().stream()
                .map(mapper::toDomainModel).toList();
    }

    @Override
    public void delete(ProveedorId id) {
        jpaRepository.deleteById(id.value());
    }

    @Override
    public boolean existsByRuc(String ruc) {
        return jpaRepository.existsByRuc(ruc);
    }
}
