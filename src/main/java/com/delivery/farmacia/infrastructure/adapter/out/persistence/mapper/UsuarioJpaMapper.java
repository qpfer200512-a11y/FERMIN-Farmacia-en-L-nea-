package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.Usuario;
import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.UsuarioJpaEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class UsuarioJpaMapper {

    private final RolJpaMapper rolJpaMapper;

    public UsuarioJpaMapper(RolJpaMapper rolJpaMapper) {
        this.rolJpaMapper = rolJpaMapper;
    }

    public Usuario toDomainModel(UsuarioJpaEntity entity) {
        return new Usuario(
                UsuarioId.of(entity.getId()),
                Email.of(entity.getEmail()),
                entity.getPasswordHash(),
                entity.isEnabled(),
                entity.getRoles().stream().map(rolJpaMapper::toDomainModel).collect(HashSet::new, HashSet::add, HashSet::addAll)
        );
    }
}

