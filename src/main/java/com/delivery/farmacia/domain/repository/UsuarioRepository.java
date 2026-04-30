package com.delivery.farmacia.domain.repository;

import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;

import java.util.List;
import java.util.Optional;

public interface UsuarioRepository {
    Usuario save(Usuario usuario);

    Optional<Usuario> findById(UsuarioId id);

    Optional<Usuario> findByEmail(Email email);

    List<Usuario> findAll();

    boolean existsByEmail(Email email);

    void delete(UsuarioId id);
}

