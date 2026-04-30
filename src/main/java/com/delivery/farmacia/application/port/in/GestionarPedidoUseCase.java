package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.response.PedidoResponse;

import java.util.UUID;

public interface GestionarPedidoUseCase {
    PedidoResponse confirmar(UUID pedidoId);
    PedidoResponse iniciarPreparacion(UUID pedidoId);
    PedidoResponse enviarADelivery(UUID pedidoId);
    PedidoResponse marcarEntregado(UUID pedidoId);
    PedidoResponse cancelar(UUID pedidoId, String motivo);
}
