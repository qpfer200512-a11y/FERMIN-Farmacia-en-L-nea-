package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.RegistrarProductoCommand;
import com.delivery.farmacia.application.dto.response.ProductoResponse;

public interface RegistrarProductoUseCase {
    ProductoResponse registrar(RegistrarProductoCommand command);
}
