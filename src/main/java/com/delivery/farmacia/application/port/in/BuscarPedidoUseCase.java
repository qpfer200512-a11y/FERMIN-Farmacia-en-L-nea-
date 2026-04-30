package com.delivery.farmacia.application.port.in;

import com.delivery.farmacia.application.dto.response.PedidoResponse;
import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;

import java.util.List;
import java.util.UUID;

public interface BuscarPedidoUseCase {
    PedidoResponse buscarPorId(UUID id);
    List<PedidoResponse> listarPorCliente(UUID clienteId);
    List<PedidoResponse> listarPorEstado(EstadoPedido estado);
    List<PedidoResponse> listarTodos();
}
