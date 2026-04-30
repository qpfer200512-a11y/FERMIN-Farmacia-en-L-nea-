package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.*;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Entidad de dominio Producto.
 * Encapsula la lógica de negocio relacionada con productos farmacéuticos.
 * No tiene dependencias externas (pura lógica de negocio).
 */
public class Producto {

    private final ProductoId id;
    private String nombre;
    private String descripcion;
    private String codigoBarras;
    private CategoriaProducto categoria;
    private Dinero precio;
    private int stockActual;
    private int stockMinimo;
    private LocalDate fechaVencimiento;
    private String laboratorio;
    private String principioActivo;
    private boolean requiereReceta;
    private boolean activo;
    private final ProveedorId proveedorId;

    // Constructor completo para reconstruir desde persistencia
    public Producto(ProductoId id, String nombre, String descripcion,
                    String codigoBarras, CategoriaProducto categoria,
                    Dinero precio, int stockActual, int stockMinimo,
                    LocalDate fechaVencimiento, String laboratorio,
                    String principioActivo, boolean requiereReceta,
                    boolean activo, ProveedorId proveedorId) {
        this.id           = Objects.requireNonNull(id, "ProductoId no puede ser nulo");
        this.proveedorId  = Objects.requireNonNull(proveedorId, "ProveedorId no puede ser nulo");
        this.setNombre(nombre);
        this.descripcion    = descripcion;
        this.codigoBarras   = codigoBarras;
        this.categoria      = Objects.requireNonNull(categoria, "Categoría no puede ser nula");
        this.setPrecio(precio);
        this.setStock(stockActual, stockMinimo);
        this.fechaVencimiento = fechaVencimiento;
        this.laboratorio      = laboratorio;
        this.principioActivo  = principioActivo;
        this.requiereReceta   = requiereReceta;
        this.activo           = activo;
    }

    // Factory method — crear nuevo producto
    public static Producto crear(String nombre, String descripcion,
                                  String codigoBarras, CategoriaProducto categoria,
                                  Dinero precio, int stockInicial, int stockMinimo,
                                  LocalDate fechaVencimiento, String laboratorio,
                                  String principioActivo, boolean requiereReceta,
                                  ProveedorId proveedorId) {
        return new Producto(
                ProductoId.generate(), nombre, descripcion, codigoBarras,
                categoria, precio, stockInicial, stockMinimo,
                fechaVencimiento, laboratorio, principioActivo,
                requiereReceta, true, proveedorId
        );
    }

    // ── Comportamientos de negocio ─────────────────────────────────────────

    /**
     * Reduce el stock al realizar una venta.
     * Lanza excepción si no hay stock suficiente.
     */
    public void reducirStock(int cantidad) {
        validarActivo();
        validarNoVencido();
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a reducir debe ser mayor a cero");
        }
        if (this.stockActual < cantidad) {
            throw new BusinessException(ErrorCode.STOCK_INSUFICIENTE,
                    String.format("Stock insuficiente para '%s'. Disponible: %d, Solicitado: %d",
                            nombre, stockActual, cantidad));
        }
        this.stockActual -= cantidad;
    }

    /**
     * Aumenta el stock al recibir mercadería.
     */
    public void reponerStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad a reponer debe ser mayor a cero");
        }
        this.stockActual += cantidad;
    }

    /**
     * Verifica si el stock está por debajo del mínimo.
     */
    public boolean tieneStockBajo() {
        return this.stockActual <= this.stockMinimo;
    }

    /**
     * Verifica si el producto está vencido.
     */
    public boolean estaVencido() {
        if (fechaVencimiento == null) return false;
        return LocalDate.now().isAfter(fechaVencimiento);
    }

    /**
     * Verifica si vence en los próximos días.
     */
    public boolean proximoAVencer(int dias) {
        if (fechaVencimiento == null) return false;
        return LocalDate.now().plusDays(dias).isAfter(fechaVencimiento);
    }

    public void actualizar(String nombre, String descripcion, Dinero precio,
                            CategoriaProducto categoria, boolean requiereReceta,
                            String laboratorio, String principioActivo) {
        this.setNombre(nombre);
        this.descripcion   = descripcion;
        this.setPrecio(precio);
        this.categoria     = Objects.requireNonNull(categoria, "Categoría no puede ser nula");
        this.requiereReceta = requiereReceta;
        this.laboratorio   = laboratorio;
        this.principioActivo = principioActivo;
    }

    public void activar()   { this.activo = true; }
    public void desactivar() { this.activo = false; }

    // ── Validaciones privadas ──────────────────────────────────────────────

    private void validarActivo() {
        if (!this.activo) {
            throw new BusinessException(ErrorCode.PRODUCTO_INACTIVO,
                    "El producto '" + nombre + "' no está activo");
        }
    }

    private void validarNoVencido() {
        if (estaVencido()) {
            throw new BusinessException(ErrorCode.PRODUCTO_VENCIDO,
                    "El producto '" + nombre + "' está vencido");
        }
    }

    private void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del producto no puede estar vacío");
        }
        if (nombre.length() > 200) {
            throw new IllegalArgumentException("El nombre no puede exceder 200 caracteres");
        }
        this.nombre = nombre.trim();
    }

    private void setPrecio(Dinero precio) {
        Objects.requireNonNull(precio, "El precio no puede ser nulo");
        this.precio = precio;
    }

    private void setStock(int stockActual, int stockMinimo) {
        if (stockActual < 0) throw new IllegalArgumentException("El stock no puede ser negativo");
        if (stockMinimo < 0) throw new IllegalArgumentException("El stock mínimo no puede ser negativo");
        this.stockActual = stockActual;
        this.stockMinimo = stockMinimo;
    }

    // ── Getters ────────────────────────────────────────────────────────────

    public ProductoId getId()             { return id; }
    public String getNombre()             { return nombre; }
    public String getDescripcion()        { return descripcion; }
    public String getCodigoBarras()       { return codigoBarras; }
    public CategoriaProducto getCategoria() { return categoria; }
    public Dinero getPrecio()             { return precio; }
    public int getStockActual()           { return stockActual; }
    public int getStockMinimo()           { return stockMinimo; }
    public LocalDate getFechaVencimiento() { return fechaVencimiento; }
    public String getLaboratorio()        { return laboratorio; }
    public String getPrincipioActivo()    { return principioActivo; }
    public boolean isRequiereReceta()     { return requiereReceta; }
    public boolean isActivo()             { return activo; }
    public ProveedorId getProveedorId()   { return proveedorId; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Producto p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Producto{id=%s, nombre='%s', stock=%d, precio=%s}"
                .formatted(id, nombre, stockActual, precio);
    }
}
