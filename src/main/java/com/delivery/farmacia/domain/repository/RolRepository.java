package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.Rol;
import com.delivery.farmacia.domain.model.valueobjects.RolId;

import java.util.List;
import java.util.Optional;

public interface RolRepository {
    Rol save(Rol rol);

    Optional<Rol> findById(RolId id);

    Optional<Rol> findByName(String name);

    List<Rol> findAll();

    boolean existsByName(String name);

    void delete(RolId id);
}

