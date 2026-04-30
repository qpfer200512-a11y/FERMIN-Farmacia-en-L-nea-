package com.delivery.farmacia.infrastructure.messaging.model;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Mensaje que se publica en RabbitMQ cuando se crea un pedido.
 * Contiene solo los datos necesarios para la notificación por email.
 */
public class PedidoCreadoEvent implements Serializable {

    private UUID pedidoId;
    private UUID clienteId;
    private String nombreCliente;
    private String emailCliente;
    private String direccionEntrega;
    private BigDecimal total;
    private int cantidadProductos;
    private LocalDateTime fechaCreacion;
    private LocalDateTime fechaEntregaEstimada;

    public PedidoCreadoEvent() {}

    public PedidoCreadoEvent(UUID pedidoId, UUID clienteId, String nombreCliente,
                              String emailCliente, String direccionEntrega,
                              BigDecimal total, int cantidadProductos,
                              LocalDateTime fechaCreacion,
                              LocalDateTime fechaEntregaEstimada) {
        this.pedidoId             = pedidoId;
        this.clienteId            = clienteId;
        this.nombreCliente        = nombreCliente;
        this.emailCliente         = emailCliente;
        this.direccionEntrega     = direccionEntrega;
        this.total                = total;
        this.cantidadProductos    = cantidadProductos;
        this.fechaCreacion        = fechaCreacion;
        this.fechaEntregaEstimada = fechaEntregaEstimada;
    }

    // Getters y Setters
    public UUID getPedidoId()                         { return pedidoId; }
    public void setPedidoId(UUID id)                  { this.pedidoId = id; }

    public UUID getClienteId()                        { return clienteId; }
    public void setClienteId(UUID id)                 { this.clienteId = id; }

    public String getNombreCliente()                  { return nombreCliente; }
    public void setNombreCliente(String n)            { this.nombreCliente = n; }

    public String getEmailCliente()                   { return emailCliente; }
    public void setEmailCliente(String e)             { this.emailCliente = e; }

    public String getDireccionEntrega()               { return direccionEntrega; }
    public void setDireccionEntrega(String d)         { this.direccionEntrega = d; }

    public BigDecimal getTotal()                      { return total; }
    public void setTotal(BigDecimal t)                { this.total = t; }

    public int getCantidadProductos()                 { return cantidadProductos; }
    public void setCantidadProductos(int c)           { this.cantidadProductos = c; }

    public LocalDateTime getFechaCreacion()           { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f)     { this.fechaCreacion = f; }

    public LocalDateTime getFechaEntregaEstimada()    { return fechaEntregaEstimada; }
    public void setFechaEntregaEstimada(LocalDateTime f) { this.fechaEntregaEstimada = f; }
}
