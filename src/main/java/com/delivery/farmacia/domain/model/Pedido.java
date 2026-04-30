package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad de dominio Pedido (Aggregate Root).
 * Contiene la lógica de negocio de los pedidos de delivery farmacéutico.
 */
public class Pedido {

    private final PedidoId id;
    private final ClienteId clienteId;
    private final List<DetallePedido> detalles;
    private EstadoPedido estado;
    private final Direccion direccionEntrega;
    private Dinero total;
    private Dinero costoDelivery;
    private String notasAdicionales;
    private final LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaEntregaEstimada;
    private String motivoCancelacion;

    public Pedido(PedidoId id, ClienteId clienteId,
                  List<DetallePedido> detalles, EstadoPedido estado,
                  Direccion direccionEntrega, Dinero total,
                  Dinero costoDelivery, String notasAdicionales,
                  LocalDateTime fechaCreacion, LocalDateTime fechaActualizacion,
                  LocalDateTime fechaEntregaEstimada, String motivoCancelacion) {
        this.id                   = Objects.requireNonNull(id, "PedidoId no puede ser nulo");
        this.clienteId            = Objects.requireNonNull(clienteId, "ClienteId no puede ser nulo");
        this.direccionEntrega     = Objects.requireNonNull(direccionEntrega, "Dirección de entrega no puede ser nula");
        this.detalles             = new ArrayList<>(detalles != null ? detalles : List.of());
        this.estado               = estado != null ? estado : EstadoPedido.PENDIENTE;
        this.total                = total != null ? total : Dinero.cero();
        this.costoDelivery        = costoDelivery != null ? costoDelivery : Dinero.cero();
        this.notasAdicionales     = notasAdicionales;
        this.fechaCreacion        = fechaCreacion != null ? fechaCreacion : LocalDateTime.now();
        this.fechaActualizacion   = fechaActualizacion != null ? fechaActualizacion : LocalDateTime.now();
        this.fechaEntregaEstimada = fechaEntregaEstimada;
        this.motivoCancelacion    = motivoCancelacion;
    }

    // Factory method — crear nuevo pedido
    public static Pedido crear(ClienteId clienteId, Direccion direccionEntrega,
                                List<DetallePedido> detalles, Dinero costoDelivery,
                                String notasAdicionales) {
        Objects.requireNonNull(detalles, "Los detalles no pueden ser nulos");
        if (detalles.isEmpty()) {
            throw new BusinessException(ErrorCode.VALIDACION_ERROR,
                    "El pedido debe tener al menos un producto");
        }

        Pedido pedido = new Pedido(
                PedidoId.generate(), clienteId, detalles,
                EstadoPedido.PENDIENTE, direccionEntrega,
                Dinero.cero(), costoDelivery, notasAdicionales,
                LocalDateTime.now(), LocalDateTime.now(),
                LocalDateTime.now().plusMinutes(45), null
        );
        pedido.calcularTotal();
        return pedido;
    }

    // ── Comportamientos de negocio ─────────────────────────────────────────

    public void confirmar() {
        cambiarEstado(EstadoPedido.CONFIRMADO);
    }

    public void iniciarPreparacion() {
        cambiarEstado(EstadoPedido.EN_PREPARACION);
    }

    public void enviarADelivery() {
        cambiarEstado(EstadoPedido.EN_CAMINO);
    }

    public void marcarEntregado() {
        cambiarEstado(EstadoPedido.ENTREGADO);
        this.fechaActualizacion = LocalDateTime.now();
    }

    public void cancelar(String motivo) {
        if (!estado.esCancelable()) {
            throw new BusinessException(ErrorCode.PEDIDO_EN_CAMINO,
                    "No se puede cancelar un pedido en estado: " + estado.name());
        }
        if (motivo == null || motivo.isBlank()) {
            throw new IllegalArgumentException("El motivo de cancelación es obligatorio");
        }
        this.estado              = EstadoPedido.CANCELADO;
        this.motivoCancelacion   = motivo;
        this.fechaActualizacion  = LocalDateTime.now();
    }

    public void agregarDetalle(DetallePedido detalle) {
        if (estado != EstadoPedido.PENDIENTE) {
            throw new BusinessException(ErrorCode.PEDIDO_YA_PROCESADO,
                    "Solo se pueden modificar pedidos en estado PENDIENTE");
        }
        Objects.requireNonNull(detalle, "El detalle no puede ser nulo");
        this.detalles.add(detalle);
        calcularTotal();
    }

    public void actualizarFechaEntregaEstimada(LocalDateTime nuevaFecha) {
        Objects.requireNonNull(nuevaFecha, "La fecha estimada no puede ser nula");
        if (nuevaFecha.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("La fecha estimada no puede ser en el pasado");
        }
        this.fechaEntregaEstimada = nuevaFecha;
    }

    private void cambiarEstado(EstadoPedido nuevoEstado) {
        if (!estado.puedeTransicionarA(nuevoEstado)) {
            throw new BusinessException(ErrorCode.OPERACION_NO_PERMITIDA,
                    "No se puede cambiar el estado de %s a %s"
                            .formatted(estado.name(), nuevoEstado.name()));
        }
        this.estado             = nuevoEstado;
        this.fechaActualizacion = LocalDateTime.now();
    }

    private void calcularTotal() {
        Dinero subtotal = detalles.stream()
                .map(DetallePedido::getSubtotal)
                .reduce(Dinero.cero(), Dinero::sumar);
        this.total = subtotal.sumar(costoDelivery);
    }

    public boolean estaActivo() {
        return !estado.esFinal();
    }

    // ── Getters ────────────────────────────────────────────────────────────

    public PedidoId getId()                         { return id; }
    public ClienteId getClienteId()                 { return clienteId; }
    public List<DetallePedido> getDetalles()         { return Collections.unmodifiableList(detalles); }
    public EstadoPedido getEstado()                  { return estado; }
    public Direccion getDireccionEntrega()           { return direccionEntrega; }
    public Dinero getTotal()                         { return total; }
    public Dinero getCostoDelivery()                 { return costoDelivery; }
    public String getNotasAdicionales()              { return notasAdicionales; }
    public LocalDateTime getFechaCreacion()          { return fechaCreacion; }
    public LocalDateTime getFechaActualizacion()     { return fechaActualizacion; }
    public LocalDateTime getFechaEntregaEstimada()   { return fechaEntregaEstimada; }
    public String getMotivoCancelacion()             { return motivoCancelacion; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Pedido{id=%s, cliente=%s, estado=%s, total=%s}"
                .formatted(id, clienteId, estado, total);
    }
}
