package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.ClienteJpaEntity;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ClienteJpaMapper {

    public ClienteJpaEntity toJpaEntity(Cliente cliente) {
        ClienteJpaEntity entity = new ClienteJpaEntity();
        entity.setId(cliente.getId().value());
        entity.setNombre(cliente.getNombre());
        entity.setApellido(cliente.getApellido());
        entity.setEmail(cliente.getEmail().value());
        entity.setTelefono(cliente.getTelefono() != null
                ? cliente.getTelefono().value() : null);
        entity.setActivo(cliente.isActivo());
        entity.setFechaRegistro(cliente.getFechaRegistro());

        // Mapear dirección principal
        Direccion dir = cliente.getDireccionPrincipal();
        if (dir != null) {
            entity.setDirCalle(dir.calle());
            entity.setDirNumero(dir.numero());
            entity.setDirDistrito(dir.distrito());
            entity.setDirCiudad(dir.ciudad());
            entity.setDirReferencia(dir.referencia());
        }
        return entity;
    }

    public Cliente toDomainModel(ClienteJpaEntity entity) {
        Direccion direccionPrincipal = null;
        if (entity.getDirCalle() != null) {
            direccionPrincipal = Direccion.of(
                    entity.getDirCalle(),
                    entity.getDirNumero(),
                    entity.getDirDistrito(),
                    entity.getDirCiudad(),
                    entity.getDirReferencia()
            );
        }

        List<Direccion> direcciones = new ArrayList<>();
        if (direccionPrincipal != null) {
            direcciones.add(direccionPrincipal);
        }

        Telefono telefono = entity.getTelefono() != null
                ? Telefono.of(entity.getTelefono()) : null;

        return new Cliente(
                ClienteId.of(entity.getId()),
                entity.getNombre(),
                entity.getApellido(),
                Email.of(entity.getEmail()),
                telefono,
                direcciones,
                direccionPrincipal,
                entity.isActivo(),
                entity.getFechaRegistro()
        );
    }
}
