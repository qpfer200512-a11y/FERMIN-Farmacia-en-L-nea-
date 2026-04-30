package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.Rol;
import com.delivery.farmacia.domain.model.valueobjects.RolId;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.RolJpaEntity;
import org.springframework.stereotype.Component;

import java.util.HashSet;

@Component
public class RolJpaMapper {

    public RolJpaEntity toJpaEntity(Rol rol) {
        RolJpaEntity entity = new RolJpaEntity();
        entity.setId(rol.getId().value());
        entity.setName(rol.getName());
        entity.setPermissions(new HashSet<>(rol.getPermissions()));
        return entity;
    }

    public Rol toDomainModel(RolJpaEntity entity) {
        return new Rol(
                RolId.of(entity.getId()),
                entity.getName(),
                new HashSet<>(entity.getPermissions())
        );
    }
}

