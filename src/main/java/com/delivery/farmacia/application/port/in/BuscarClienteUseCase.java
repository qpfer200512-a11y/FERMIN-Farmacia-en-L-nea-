package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.response.ClienteResponse;

import java.util.List;
import java.util.UUID;

public interface BuscarClienteUseCase {
    ClienteResponse buscarPorId(UUID id);
    ClienteResponse buscarPorEmail(String email);
    List<ClienteResponse> listarTodos();
    List<ClienteResponse> listarActivos();
}
