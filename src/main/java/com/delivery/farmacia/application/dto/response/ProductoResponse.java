package com.delivery.farmacia.application.dto.response;

import com.delivery.farmacia.domain.model.valueobjects.CategoriaProducto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public class ProductoResponse {

    private UUID id;
    private String nombre;
    private String descripcion;
    private String codigoBarras;
    private CategoriaProducto categoria;
    private BigDecimal precio;
    private int stockActual;
    private int stockMinimo;
    private boolean stockBajo;
    private LocalDate fechaVencimiento;
    private boolean vencido;
    private String laboratorio;
    private String principioActivo;
    private boolean requiereReceta;
    private boolean activo;
    private UUID proveedorId;
    private String nombreProveedor;

    // Builder pattern
    private ProductoResponse() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ProductoResponse response = new ProductoResponse();

        public Builder id(UUID id)                          { response.id = id; return this; }
        public Builder nombre(String nombre)                { response.nombre = nombre; return this; }
        public Builder descripcion(String descripcion)      { response.descripcion = descripcion; return this; }
        public Builder codigoBarras(String cb)              { response.codigoBarras = cb; return this; }
        public Builder categoria(CategoriaProducto cat)     { response.categoria = cat; return this; }
        public Builder precio(BigDecimal precio)            { response.precio = precio; return this; }
        public Builder stockActual(int stock)               { response.stockActual = stock; return this; }
        public Builder stockMinimo(int min)                 { response.stockMinimo = min; return this; }
        public Builder stockBajo(boolean bajo)              { response.stockBajo = bajo; return this; }
        public Builder fechaVencimiento(LocalDate fecha)    { response.fechaVencimiento = fecha; return this; }
        public Builder vencido(boolean vencido)             { response.vencido = vencido; return this; }
        public Builder laboratorio(String lab)              { response.laboratorio = lab; return this; }
        public Builder principioActivo(String pa)           { response.principioActivo = pa; return this; }
        public Builder requiereReceta(boolean req)          { response.requiereReceta = req; return this; }
        public Builder activo(boolean activo)               { response.activo = activo; return this; }
        public Builder proveedorId(UUID pid)                { response.proveedorId = pid; return this; }
        public Builder nombreProveedor(String nombre)       { response.nombreProveedor = nombre; return this; }
        public ProductoResponse build()                     { return response; }
    }

    // Getters
    public UUID getId()                     { return id; }
    public String getNombre()               { return nombre; }
    public String getDescripcion()          { return descripcion; }
    public String getCodigoBarras()         { return codigoBarras; }
    public CategoriaProducto getCategoria() { return categoria; }
    public BigDecimal getPrecio()           { return precio; }
    public int getStockActual()             { return stockActual; }
    public int getStockMinimo()             { return stockMinimo; }
    public boolean isStockBajo()            { return stockBajo; }
    public LocalDate getFechaVencimiento()  { return fechaVencimiento; }
    public boolean isVencido()              { return vencido; }
    public String getLaboratorio()          { return laboratorio; }
    public String getPrincipioActivo()      { return principioActivo; }
    public boolean isRequiereReceta()       { return requiereReceta; }
    public boolean isActivo()               { return activo; }
    public UUID getProveedorId()            { return proveedorId; }
    public String getNombreProveedor()      { return nombreProveedor; }
}
