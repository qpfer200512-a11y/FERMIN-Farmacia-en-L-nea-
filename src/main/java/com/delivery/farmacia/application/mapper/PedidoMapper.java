package com.delivery.farmacia.application.mapper;

import com.delivery.farmacia.application.dto.response.PedidoResponse;
import com.delivery.farmacia.domain.model.Cliente;
import com.delivery.farmacia.domain.model.Pedido;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoMapper {

    public PedidoResponse toResponse(Pedido pedido, Cliente cliente) {
        List<PedidoResponse.DetallePedidoResponse> detalles = pedido.getDetalles().stream()
                .map(d -> PedidoResponse.DetallePedidoResponse.builder()
                        .productoId(d.getProductoId().value())
                        .nombreProducto(d.getNombreProducto())
                        .cantidad(d.getCantidad())
                        .precioUnitario(d.getPrecioUnitario().valor())
                        .subtotal(d.getSubtotal().valor())
                        .build())
                .toList();

        return PedidoResponse.builder()
                .id(pedido.getId().value())
                .clienteId(pedido.getClienteId().value())
                .nombreCliente(cliente != null ? cliente.nombreCompleto() : null)
                .detalles(detalles)
                .estado(pedido.getEstado())
                .direccionEntrega(pedido.getDireccionEntrega().direccionCompleta())
                .subtotal(pedido.getDetalles().stream()
                        .map(d -> d.getSubtotal().valor())
                        .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add))
                .costoDelivery(pedido.getCostoDelivery().valor())
                .total(pedido.getTotal().valor())
                .notasAdicionales(pedido.getNotasAdicionales())
                .fechaCreacion(pedido.getFechaCreacion())
                .fechaActualizacion(pedido.getFechaActualizacion())
                .fechaEntregaEstimada(pedido.getFechaEntregaEstimada())
                .motivoCancelacion(pedido.getMotivoCancelacion())
                .build();
    }
}
