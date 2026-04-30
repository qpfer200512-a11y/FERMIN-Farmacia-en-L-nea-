package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.Proveedor;
import com.delivery.farmacia.domain.model.valueobjects.ProveedorId;

import java.util.List;
import java.util.Optional;

public interface ProveedorRepository {

    Proveedor save(Proveedor proveedor);

    Optional<Proveedor> findById(ProveedorId id);

    Optional<Proveedor> findByRuc(String ruc);

    List<Proveedor> findAll();

    List<Proveedor> findActivos();

    void delete(ProveedorId id);

    boolean existsByRuc(String ruc);
}
