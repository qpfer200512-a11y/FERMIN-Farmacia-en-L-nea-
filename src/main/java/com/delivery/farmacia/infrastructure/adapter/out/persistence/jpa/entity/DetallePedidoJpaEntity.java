package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.util.UUID;

@Entity
@Table(name = "detalle_pedidos", indexes = {
        @Index(name = "idx_detalle_pedido",   columnList = "pedido_id"),
        @Index(name = "idx_detalle_producto",  columnList = "producto_id")
})
public class DetallePedidoJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id", nullable = false)
    private PedidoJpaEntity pedido;

    @Column(name = "producto_id", nullable = false)
    private UUID productoId;

    @Column(name = "nombre_producto", nullable = false, length = 200)
    private String nombreProducto;

    @Column(name = "cantidad", nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    @Column(name = "subtotal", nullable = false, precision = 10, scale = 2)
    private BigDecimal subtotal;

    public DetallePedidoJpaEntity() {}

    // Getters y Setters
    public Long getId()                         { return id; }
    public void setId(Long id)                  { this.id = id; }

    public PedidoJpaEntity getPedido()          { return pedido; }
    public void setPedido(PedidoJpaEntity p)    { this.pedido = p; }

    public UUID getProductoId()                 { return productoId; }
    public void setProductoId(UUID p)           { this.productoId = p; }

    public String getNombreProducto()           { return nombreProducto; }
    public void setNombreProducto(String n)     { this.nombreProducto = n; }

    public int getCantidad()                    { return cantidad; }
    public void setCantidad(int c)              { this.cantidad = c; }

    public BigDecimal getPrecioUnitario()       { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal p) { this.precioUnitario = p; }

    public BigDecimal getSubtotal()             { return subtotal; }
    public void setSubtotal(BigDecimal s)       { this.subtotal = s; }
}
