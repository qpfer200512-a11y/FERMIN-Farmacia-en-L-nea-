package com.delivery.farmacia.application.mapper;

import com.delivery.farmacia.application.dto.response.ClienteResponse;
import com.delivery.farmacia.domain.model.Cliente;
import org.springframework.stereotype.Component;

@Component
public class ClienteMapper {

    public ClienteResponse toResponse(Cliente cliente) {
        return ClienteResponse.builder()
                .id(cliente.getId().value())
                .nombre(cliente.getNombre())
                .apellido(cliente.getApellido())
                .nombreCompleto(cliente.nombreCompleto())
                .email(cliente.getEmail().value())
                .telefono(cliente.getTelefono() != null
                        ? cliente.getTelefono().value() : null)
                .direccionPrincipal(cliente.getDireccionPrincipal() != null
                        ? cliente.getDireccionPrincipal().direccionCompleta() : null)
                .activo(cliente.isActivo())
                .fechaRegistro(cliente.getFechaRegistro())
                .build();
    }
}
