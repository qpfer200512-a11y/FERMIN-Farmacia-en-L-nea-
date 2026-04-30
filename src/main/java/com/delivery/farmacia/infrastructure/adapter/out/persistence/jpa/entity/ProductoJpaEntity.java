package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity;

import com.delivery.farmacia.domain.model.valueobjects.CategoriaProducto;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "productos", indexes = {
        @Index(name = "idx_producto_codigo_barras", columnList = "codigo_barras"),
        @Index(name = "idx_producto_categoria",    columnList = "categoria"),
        @Index(name = "idx_producto_proveedor",    columnList = "proveedor_id"),
        @Index(name = "idx_producto_activo",       columnList = "activo")
})
public class ProductoJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 200)
    private String nombre;

    @Column(name = "descripcion", length = 500)
    private String descripcion;

    @Column(name = "codigo_barras", unique = true, length = 50)
    private String codigoBarras;

    @Enumerated(EnumType.STRING)
    @Column(name = "categoria", nullable = false, length = 50)
    private CategoriaProducto categoria;

    @Column(name = "precio", nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock_actual", nullable = false)
    private int stockActual;

    @Column(name = "stock_minimo", nullable = false)
    private int stockMinimo;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "laboratorio", length = 100)
    private String laboratorio;

    @Column(name = "principio_activo", length = 200)
    private String principioActivo;

    @Column(name = "requiere_receta", nullable = false)
    private boolean requiereReceta;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "proveedor_id", nullable = false)
    private UUID proveedorId;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProductoJpaEntity() {}

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters y Setters
    public UUID getId()                         { return id; }
    public void setId(UUID id)                  { this.id = id; }

    public String getNombre()                   { return nombre; }
    public void setNombre(String nombre)        { this.nombre = nombre; }

    public String getDescripcion()              { return descripcion; }
    public void setDescripcion(String d)        { this.descripcion = d; }

    public String getCodigoBarras()             { return codigoBarras; }
    public void setCodigoBarras(String c)       { this.codigoBarras = c; }

    public CategoriaProducto getCategoria()     { return categoria; }
    public void setCategoria(CategoriaProducto c) { this.categoria = c; }

    public BigDecimal getPrecio()               { return precio; }
    public void setPrecio(BigDecimal precio)    { this.precio = precio; }

    public int getStockActual()                 { return stockActual; }
    public void setStockActual(int s)           { this.stockActual = s; }

    public int getStockMinimo()                 { return stockMinimo; }
    public void setStockMinimo(int s)           { this.stockMinimo = s; }

    public LocalDate getFechaVencimiento()      { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate f) { this.fechaVencimiento = f; }

    public String getLaboratorio()              { return laboratorio; }
    public void setLaboratorio(String l)        { this.laboratorio = l; }

    public String getPrincipioActivo()          { return principioActivo; }
    public void setPrincipioActivo(String p)    { this.principioActivo = p; }

    public boolean isRequiereReceta()           { return requiereReceta; }
    public void setRequiereReceta(boolean r)    { this.requiereReceta = r; }

    public boolean isActivo()                   { return activo; }
    public void setActivo(boolean activo)       { this.activo = activo; }

    public UUID getProveedorId()                { return proveedorId; }
    public void setProveedorId(UUID p)          { this.proveedorId = p; }

    public LocalDateTime getCreatedAt()         { return createdAt; }
    public void setCreatedAt(LocalDateTime c)   { this.createdAt = c; }

    public LocalDateTime getUpdatedAt()         { return updatedAt; }
    public void setUpdatedAt(LocalDateTime u)   { this.updatedAt = u; }
}
