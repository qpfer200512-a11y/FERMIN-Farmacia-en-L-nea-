package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.valueobjects.ClienteId;
import com.delivery.farmacia.domain.model.valueobjects.Email;

import java.util.List;
import java.util.Optional;

public interface ClienteRepository {

    Cliente save(Cliente cliente);

    Optional<Cliente> findById(ClienteId id);

    Optional<Cliente> findByEmail(Email email);

    List<Cliente> findAll();

    List<Cliente> findActivos();

    void delete(ClienteId id);

    boolean existsByEmail(Email email);
}
