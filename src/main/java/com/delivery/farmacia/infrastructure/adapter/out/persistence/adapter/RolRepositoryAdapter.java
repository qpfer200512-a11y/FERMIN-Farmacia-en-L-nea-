package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.Rol;
import com.delivery.farmacia.domain.model.valueobjects.RolId;
import com.delivery.farmacia.domain.repository.RolRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.RolJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.RolJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.util.List;
import java.util.Optional;

@Adapter
public class RolRepositoryAdapter implements RolRepository {

    private final RolJpaRepository jpaRepository;
    private final RolJpaMapper mapper;

    public RolRepositoryAdapter(RolJpaRepository jpaRepository, RolJpaMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Rol save(Rol rol) {
        var entity = jpaRepository.findById(rol.getId().value()).orElseGet(() -> {
            var created = new com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.RolJpaEntity();
            created.setId(rol.getId().value());
            return created;
        });
        entity.setName(rol.getName());
        entity.setPermissions(new java.util.HashSet<>(rol.getPermissions()));
        var saved = jpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Rol> findById(RolId id) {
        return jpaRepository.findById(id.value()).map(mapper::toDomainModel);
    }

    @Override
    public Optional<Rol> findByName(String name) {
        return jpaRepository.findByName(name).map(mapper::toDomainModel);
    }

    @Override
    public List<Rol> findAll() {
        return jpaRepository.findAll().stream().map(mapper::toDomainModel).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByName(name);
    }

    @Override
    public void delete(RolId id) {
        jpaRepository.deleteById(id.value());
    }
}
