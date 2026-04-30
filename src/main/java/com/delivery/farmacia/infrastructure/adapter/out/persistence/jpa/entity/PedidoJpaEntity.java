package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity;

import com.delivery.farmacia.domain.model.valueobjects.EstadoPedido;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "pedidos", indexes = {
        @Index(name = "idx_pedido_cliente",  columnList = "cliente_id"),
        @Index(name = "idx_pedido_estado",   columnList = "estado"),
        @Index(name = "idx_pedido_fecha",    columnList = "fecha_creacion")
})
public class PedidoJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "cliente_id", nullable = false)
    private UUID clienteId;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 30)
    private EstadoPedido estado;

    // Dirección de entrega aplanada
    @Column(name = "dir_entrega_calle",     length = 200)
    private String dirEntregaCalle;

    @Column(name = "dir_entrega_numero",    length = 20)
    private String dirEntregaNumero;

    @Column(name = "dir_entrega_distrito",  length = 100)
    private String dirEntregaDistrito;

    @Column(name = "dir_entrega_ciudad",    length = 100)
    private String dirEntregaCiudad;

    @Column(name = "dir_entrega_referencia", length = 300)
    private String dirEntregaReferencia;

    @Column(name = "costo_delivery", nullable = false, precision = 10, scale = 2)
    private BigDecimal costoDelivery;

    @Column(name = "total", nullable = false, precision = 10, scale = 2)
    private BigDecimal total;

    @Column(name = "notas_adicionales", length = 500)
    private String notasAdicionales;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_actualizacion", nullable = false)
    private LocalDateTime fechaActualizacion;

    @Column(name = "fecha_entrega_estimada")
    private LocalDateTime fechaEntregaEstimada;

    @Column(name = "motivo_cancelacion", length = 300)
    private String motivoCancelacion;

    @OneToMany(mappedBy = "pedido", cascade = CascadeType.ALL,
               orphanRemoval = true, fetch = FetchType.EAGER)
    private List<DetallePedidoJpaEntity> detalles = new ArrayList<>();

    public PedidoJpaEntity() {}

    @PrePersist
    public void prePersist() {
        this.fechaCreacion      = LocalDateTime.now();
        this.fechaActualizacion = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.fechaActualizacion = LocalDateTime.now();
    }

    // Getters y Setters
    public UUID getId()                          { return id; }
    public void setId(UUID id)                   { this.id = id; }

    public UUID getClienteId()                   { return clienteId; }
    public void setClienteId(UUID c)             { this.clienteId = c; }

    public EstadoPedido getEstado()              { return estado; }
    public void setEstado(EstadoPedido e)        { this.estado = e; }

    public String getDirEntregaCalle()           { return dirEntregaCalle; }
    public void setDirEntregaCalle(String d)     { this.dirEntregaCalle = d; }

    public String getDirEntregaNumero()          { return dirEntregaNumero; }
    public void setDirEntregaNumero(String d)    { this.dirEntregaNumero = d; }

    public String getDirEntregaDistrito()        { return dirEntregaDistrito; }
    public void setDirEntregaDistrito(String d)  { this.dirEntregaDistrito = d; }

    public String getDirEntregaCiudad()          { return dirEntregaCiudad; }
    public void setDirEntregaCiudad(String d)    { this.dirEntregaCiudad = d; }

    public String getDirEntregaReferencia()      { return dirEntregaReferencia; }
    public void setDirEntregaReferencia(String d) { this.dirEntregaReferencia = d; }

    public BigDecimal getCostoDelivery()         { return costoDelivery; }
    public void setCostoDelivery(BigDecimal c)   { this.costoDelivery = c; }

    public BigDecimal getTotal()                 { return total; }
    public void setTotal(BigDecimal t)           { this.total = t; }

    public String getNotasAdicionales()          { return notasAdicionales; }
    public void setNotasAdicionales(String n)    { this.notasAdicionales = n; }

    public LocalDateTime getFechaCreacion()      { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime f) { this.fechaCreacion = f; }

    public LocalDateTime getFechaActualizacion() { return fechaActualizacion; }
    public void setFechaActualizacion(LocalDateTime f) { this.fechaActualizacion = f; }

    public LocalDateTime getFechaEntregaEstimada() { return fechaEntregaEstimada; }
    public void setFechaEntregaEstimada(LocalDateTime f) { this.fechaEntregaEstimada = f; }

    public String getMotivoCancelacion()         { return motivoCancelacion; }
    public void setMotivoCancelacion(String m)   { this.motivoCancelacion = m; }

    public List<DetallePedidoJpaEntity> getDetalles() { return detalles; }
    public void setDetalles(List<DetallePedidoJpaEntity> d) { this.detalles = d; }
}
