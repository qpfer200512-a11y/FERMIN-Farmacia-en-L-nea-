package com.delivery.farmacia.application.dto.command;

import com.delivery.farmacia.domain.model.valueobjects.CategoriaProducto;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class RegistrarProductoCommand {

    @NotBlank(message = "El nombre del producto es obligatorio")
    @Size(max = 200, message = "El nombre no puede exceder 200 caracteres")
    private String nombre;

    @Size(max = 500, message = "La descripción no puede exceder 500 caracteres")
    private String descripcion;

    @Size(max = 50, message = "El código de barras no puede exceder 50 caracteres")
    private String codigoBarras;

    @NotNull(message = "La categoría es obligatoria")
    private CategoriaProducto categoria;

    @NotNull(message = "El precio es obligatorio")
    @DecimalMin(value = "0.01", message = "El precio debe ser mayor a cero")
    private BigDecimal precio;

    @NotNull(message = "El stock inicial es obligatorio")
    @Min(value = 0, message = "El stock no puede ser negativo")
    private Integer stockInicial;

    @NotNull(message = "El stock mínimo es obligatorio")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo;

    @Future(message = "La fecha de vencimiento debe ser futura")
    private LocalDate fechaVencimiento;

    @Size(max = 100, message = "El laboratorio no puede exceder 100 caracteres")
    private String laboratorio;

    @Size(max = 200, message = "El principio activo no puede exceder 200 caracteres")
    private String principioActivo;

    private boolean requiereReceta;

    @NotNull(message = "El proveedor es obligatorio")
    private UUID proveedorId;

    // Getters y Setters
    public String getNombre()           { return nombre; }
    public void setNombre(String n)     { this.nombre = n; }

    public String getDescripcion()           { return descripcion; }
    public void setDescripcion(String d)     { this.descripcion = d; }

    public String getCodigoBarras()          { return codigoBarras; }
    public void setCodigoBarras(String c)    { this.codigoBarras = c; }

    public CategoriaProducto getCategoria()        { return categoria; }
    public void setCategoria(CategoriaProducto c)  { this.categoria = c; }

    public BigDecimal getPrecio()            { return precio; }
    public void setPrecio(BigDecimal p)      { this.precio = p; }

    public Integer getStockInicial()         { return stockInicial; }
    public void setStockInicial(Integer s)   { this.stockInicial = s; }

    public Integer getStockMinimo()          { return stockMinimo; }
    public void setStockMinimo(Integer s)    { this.stockMinimo = s; }

    public LocalDate getFechaVencimiento()         { return fechaVencimiento; }
    public void setFechaVencimiento(LocalDate f)   { this.fechaVencimiento = f; }

    public String getLaboratorio()           { return laboratorio; }
    public void setLaboratorio(String l)     { this.laboratorio = l; }

    public String getPrincipioActivo()           { return principioActivo; }
    public void setPrincipioActivo(String p)     { this.principioActivo = p; }

    public boolean isRequiereReceta()            { return requiereReceta; }
    public void setRequiereReceta(boolean r)     { this.requiereReceta = r; }

    public UUID getProveedorId()         { return proveedorId; }
    public void setProveedorId(UUID p)   { this.proveedorId = p; }
}
