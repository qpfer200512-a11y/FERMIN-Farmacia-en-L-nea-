package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.ActualizarClienteCommand;
import com.delivery.farmacia.application.dto.response.ClienteResponse;

import java.util.UUID;

public interface ActualizarClienteUseCase {
    ClienteResponse actualizar(UUID id, ActualizarClienteCommand command);
}

