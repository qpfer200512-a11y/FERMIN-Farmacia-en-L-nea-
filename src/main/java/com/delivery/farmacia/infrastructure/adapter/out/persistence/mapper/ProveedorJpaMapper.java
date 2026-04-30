package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.Proveedor;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.ProveedorJpaEntity;
import org.springframework.stereotype.Component;

@Component
public class ProveedorJpaMapper {

    public ProveedorJpaEntity toJpaEntity(Proveedor proveedor) {
        ProveedorJpaEntity entity = new ProveedorJpaEntity();
        entity.setId(proveedor.getId().value());
        entity.setRazonSocial(proveedor.getRazonSocial());
        entity.setRuc(proveedor.getRuc());
        entity.setEmail(proveedor.getEmail().value());
        entity.setTelefono(proveedor.getTelefono() != null
                ? proveedor.getTelefono().value() : null);
        entity.setContactoNombre(proveedor.getContactoNombre());
        entity.setActivo(proveedor.isActivo());

        Direccion dir = proveedor.getDireccion();
        if (dir != null) {
            entity.setDirCalle(dir.calle());
            entity.setDirNumero(dir.numero());
            entity.setDirDistrito(dir.distrito());
            entity.setDirCiudad(dir.ciudad());
            entity.setDirReferencia(dir.referencia());
        }
        return entity;
    }

    public Proveedor toDomainModel(ProveedorJpaEntity entity) {
        Direccion direccion = null;
        if (entity.getDirCalle() != null) {
            direccion = Direccion.of(
                    entity.getDirCalle(),
                    entity.getDirNumero(),
                    entity.getDirDistrito(),
                    entity.getDirCiudad(),
                    entity.getDirReferencia()
            );
        }

        Telefono telefono = entity.getTelefono() != null
                ? Telefono.of(entity.getTelefono()) : null;

        return new Proveedor(
                ProveedorId.of(entity.getId()),
                entity.getRazonSocial(),
                entity.getRuc(),
                Email.of(entity.getEmail()),
                telefono,
                direccion,
                entity.getContactoNombre(),
                entity.isActivo()
        );
    }
}
