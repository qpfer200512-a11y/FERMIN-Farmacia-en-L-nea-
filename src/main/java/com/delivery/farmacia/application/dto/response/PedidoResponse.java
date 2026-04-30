package com.delivery.farmacia.application.dto.response;

import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class PedidoResponse {

    private UUID id;
    private UUID clienteId;
    private String nombreCliente;
    private List<DetallePedidoResponse> detalles;
    private EstadoPedido estado;
    private String direccionEntrega;
    private BigDecimal subtotal;
    private BigDecimal costoDelivery;
    private BigDecimal total;
    private String notasAdicionales;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaActualizacion;
    private LocalDateTime fechaEntregaEstimada;
    private String motivoCancelacion;

    private PedidoResponse() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final PedidoResponse r = new PedidoResponse();

        public Builder id(UUID id)                              { r.id = id; return this; }
        public Builder clienteId(UUID cid)                     { r.clienteId = cid; return this; }
        public Builder nombreCliente(String nc)                 { r.nombreCliente = nc; return this; }
        public Builder detalles(List<DetallePedidoResponse> d) { r.detalles = d; return this; }
        public Builder estado(EstadoPedido estado)              { r.estado = estado; return this; }
        public Builder direccionEntrega(String dir)             { r.direccionEntrega = dir; return this; }
        public Builder subtotal(BigDecimal sub)                 { r.subtotal = sub; return this; }
        public Builder costoDelivery(BigDecimal cd)             { r.costoDelivery = cd; return this; }
        public Builder total(BigDecimal total)                  { r.total = total; return this; }
        public Builder notasAdicionales(String notas)           { r.notasAdicionales = notas; return this; }
        public Builder fechaCreacion(LocalDateTime fc)          { r.fechaCreacion = fc; return this; }
        public Builder fechaActualizacion(LocalDateTime fa)     { r.fechaActualizacion = fa; return this; }
        public Builder fechaEntregaEstimada(LocalDateTime fee)  { r.fechaEntregaEstimada = fee; return this; }
        public Builder motivoCancelacion(String mc)             { r.motivoCancelacion = mc; return this; }
        public PedidoResponse build()                           { return r; }
    }

    // ── Inner class DetallePedidoResponse ─────────────────────────────────
    public static class DetallePedidoResponse {
        private UUID productoId;
        private String nombreProducto;
        private int cantidad;
        private BigDecimal precioUnitario;
        private BigDecimal subtotal;

        private DetallePedidoResponse() {}

        public static DetallePedidoResponse.Builder builder() {
            return new DetallePedidoResponse.Builder();
        }

        public static class Builder {
            private final DetallePedidoResponse r = new DetallePedidoResponse();
            public Builder productoId(UUID pid)         { r.productoId = pid; return this; }
            public Builder nombreProducto(String n)     { r.nombreProducto = n; return this; }
            public Builder cantidad(int c)              { r.cantidad = c; return this; }
            public Builder precioUnitario(BigDecimal p) { r.precioUnitario = p; return this; }
            public Builder subtotal(BigDecimal s)       { r.subtotal = s; return this; }
            public DetallePedidoResponse build()        { return r; }
        }

        public UUID getProductoId()         { return productoId; }
        public String getNombreProducto()   { return nombreProducto; }
        public int getCantidad()            { return cantidad; }
        public BigDecimal getPrecioUnitario() { return precioUnitario; }
        public BigDecimal getSubtotal()     { return subtotal; }
    }

    // Getters
    public UUID getId()                         { return id; }
    public UUID getClienteId()                  { return clienteId; }
    public String getNombreCliente()            { return nombreCliente; }
    public List<DetallePedidoResponse> getDetalles() { return detalles; }
    public EstadoPedido getEstado()             { return estado; }
    public String getDireccionEntrega()         { return direccionEntrega; }
    public BigDecimal getSubtotal()             { return subtotal; }
    public BigDecimal getCostoDelivery()        { return costoDelivery; }
    public BigDecimal getTotal()                { return total; }
    public String getNotasAdicionales()         { return notasAdicionales; }
    public LocalDateTime getFechaCreacion()     { return fechaCreacion; }
    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public LocalDateTime getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public String getMotivoCancelacion()        { return motivoCancelacion; }
}
