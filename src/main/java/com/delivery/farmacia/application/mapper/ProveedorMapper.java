package com.delivery.farmacia.application.mapper;

import com.delivery.farmacia.application.dto.response.ProveedorResponse;
import com.delivery.farmacia.domain.model.Proveedor;
import org.springframework.stereotype.Component;

@Component
public class ProveedorMapper {

    public ProveedorResponse toResponse(Proveedor proveedor) {
        return ProveedorResponse.builder()
                .id(proveedor.getId().value())
                .razonSocial(proveedor.getRazonSocial())
                .ruc(proveedor.getRuc())
                .email(proveedor.getEmail().value())
                .telefono(proveedor.getTelefono() != null
                        ? proveedor.getTelefono().value() : null)
                .direccion(proveedor.getDireccion() != null
                        ? proveedor.getDireccion().direccionCompleta() : null)
                .contactoNombre(proveedor.getContactoNombre())
                .activo(proveedor.isActivo())
                .build();
    }
}
