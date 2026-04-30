package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.RegistrarClienteCommand;
import com.delivery.farmacia.application.dto.response.ClienteResponse;

public interface RegistrarClienteUseCase {
    ClienteResponse registrar(RegistrarClienteCommand command);
}
