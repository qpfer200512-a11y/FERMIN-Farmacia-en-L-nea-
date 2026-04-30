package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.RegistrarProveedorCommand;
import com.delivery.farmacia.application.dto.response.ProveedorResponse;

public interface RegistrarProveedorUseCase {
    ProveedorResponse registrar(RegistrarProveedorCommand command);
}
