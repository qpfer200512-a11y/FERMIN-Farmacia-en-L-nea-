package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.command.CrearPedidoCommand;
import com.delivery.farmacia.application.dto.response.PedidoResponse;

public interface CrearPedidoUseCase {
    PedidoResponse crear(CrearPedidoCommand command);
}
