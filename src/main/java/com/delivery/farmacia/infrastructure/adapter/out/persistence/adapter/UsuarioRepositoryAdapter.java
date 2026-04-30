package com.delivery.farmacia.infrastructure.adapter.out.persistence.adapter;

import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;
import com.delivery.farmacia.domain.repository.UsuarioRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.UsuarioJpaEntity;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.RolJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.repository.UsuarioJpaRepository;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper.UsuarioJpaMapper;
import com.delivery.farmacia.shared.annotation.Adapter;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

@Adapter
public class UsuarioRepositoryAdapter implements UsuarioRepository {

    private final UsuarioJpaRepository usuarioJpaRepository;
    private final RolJpaRepository rolJpaRepository;
    private final UsuarioJpaMapper mapper;

    public UsuarioRepositoryAdapter(
            UsuarioJpaRepository usuarioJpaRepository,
            RolJpaRepository rolJpaRepository,
            UsuarioJpaMapper mapper
    ) {
        this.usuarioJpaRepository = usuarioJpaRepository;
        this.rolJpaRepository = rolJpaRepository;
        this.mapper = mapper;
    }

    @Override
    public Usuario save(Usuario usuario) {
        UsuarioJpaEntity entity = usuarioJpaRepository.findById(usuario.getId().value()).orElseGet(() -> {
            UsuarioJpaEntity created = new UsuarioJpaEntity();
            created.setId(usuario.getId().value());
            return created;
        });
        entity.setEmail(usuario.getEmail().value());
        entity.setPasswordHash(usuario.getPasswordHash());
        entity.setEnabled(usuario.isEnabled());

        java.util.Set<com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.RolJpaEntity> roleEntities =
                usuario.getRoles().stream()
                        .map(r -> rolJpaRepository.findById(r.getId().value()).orElseThrow())
                        .collect(java.util.stream.Collectors.toSet());
        entity.setRoles(roleEntities);

        var saved = usuarioJpaRepository.save(entity);
        return mapper.toDomainModel(saved);
    }

    @Override
    public Optional<Usuario> findById(UsuarioId id) {
        return usuarioJpaRepository.findById(id.value()).map(mapper::toDomainModel);
    }

    @Override
    public Optional<Usuario> findByEmail(Email email) {
        return usuarioJpaRepository.findByEmail(email.value()).map(mapper::toDomainModel);
    }

    @Override
    public List<Usuario> findAll() {
        return usuarioJpaRepository.findAll().stream().map(mapper::toDomainModel).toList();
    }

    @Override
    public boolean existsByEmail(Email email) {
        return usuarioJpaRepository.existsByEmail(email.value());
    }

    @Override
    public void delete(UsuarioId id) {
        usuarioJpaRepository.deleteById(id.value());
    }
}
