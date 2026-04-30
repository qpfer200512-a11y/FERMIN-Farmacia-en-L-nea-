package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.response.ProveedorResponse;

import java.util.List;
import java.util.UUID;

public interface BuscarProveedorUseCase {
    ProveedorResponse buscarPorId(UUID id);
    ProveedorResponse buscarPorRuc(String ruc);
    List<ProveedorResponse> listarTodos();
    List<ProveedorResponse> listarActivos();
}
