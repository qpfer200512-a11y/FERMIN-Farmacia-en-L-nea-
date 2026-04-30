package com.delivery.farmacia.infrastructure.adapter.out.persistence.mapper;

import com.delivery.farmacia.domain.model.DetallePedido;
import com.delivery.farmacia.domain.model.Pedido;
import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.DetallePedidoJpaEntity;
import com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity.PedidoJpaEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PedidoJpaMapper {

    public PedidoJpaEntity toJpaEntity(Pedido pedido) {
        PedidoJpaEntity entity = new PedidoJpaEntity();
        entity.setId(pedido.getId().value());
        entity.setClienteId(pedido.getClienteId().value());
        entity.setEstado(pedido.getEstado());

        Direccion dir = pedido.getDireccionEntrega();
        entity.setDirEntregaCalle(dir.calle());
        entity.setDirEntregaNumero(dir.numero());
        entity.setDirEntregaDistrito(dir.distrito());
        entity.setDirEntregaCiudad(dir.ciudad());
        entity.setDirEntregaReferencia(dir.referencia());

        entity.setCostoDelivery(pedido.getCostoDelivery().valor());
        entity.setTotal(pedido.getTotal().valor());
        entity.setNotasAdicionales(pedido.getNotasAdicionales());
        entity.setFechaCreacion(pedido.getFechaCreacion());
        entity.setFechaActualizacion(pedido.getFechaActualizacion());
        entity.setFechaEntregaEstimada(pedido.getFechaEntregaEstimada());
        entity.setMotivoCancelacion(pedido.getMotivoCancelacion());

        // Mapear detalles
        List<DetallePedidoJpaEntity> detallesEntity = pedido.getDetalles().stream()
                .map(d -> {
                    DetallePedidoJpaEntity de = new DetallePedidoJpaEntity();
                    de.setPedido(entity);
                    de.setProductoId(d.getProductoId().value());
                    de.setNombreProducto(d.getNombreProducto());
                    de.setCantidad(d.getCantidad());
                    de.setPrecioUnitario(d.getPrecioUnitario().valor());
                    de.setSubtotal(d.getSubtotal().valor());
                    return de;
                })
                .toList();
        entity.setDetalles(detallesEntity);
        return entity;
    }

    public Pedido toDomainModel(PedidoJpaEntity entity) {
        Direccion direccionEntrega = Direccion.of(
                entity.getDirEntregaCalle(),
                entity.getDirEntregaNumero(),
                entity.getDirEntregaDistrito(),
                entity.getDirEntregaCiudad(),
                entity.getDirEntregaReferencia()
        );

        List<DetallePedido> detalles = entity.getDetalles().stream()
                .map(d -> new DetallePedido(
                        ProductoId.of(d.getProductoId()),
                        d.getNombreProducto(),
                        d.getCantidad(),
                        Dinero.of(d.getPrecioUnitario())
                ))
                .toList();

        return new Pedido(
                PedidoId.of(entity.getId()),
                ClienteId.of(entity.getClienteId()),
                detalles,
                entity.getEstado(),
                direccionEntrega,
                Dinero.of(entity.getTotal()),
                Dinero.of(entity.getCostoDelivery()),
                entity.getNotasAdicionales(),
                entity.getFechaCreacion(),
                entity.getFechaActualizacion(),
                entity.getFechaEntregaEstimada(),
                entity.getMotivoCancelacion()
        );
    }
}
