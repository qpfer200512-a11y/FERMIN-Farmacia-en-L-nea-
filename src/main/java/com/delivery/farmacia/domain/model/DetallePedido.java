package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.Dinero;
import com.delivery.farmacia.domain.model.valueobjects.ProductoId;

import java.util.Objects;

/**
 * Entidad de dominio DetallePedido.
 * Representa un ítem dentro de un pedido (producto + cantidad + precio).
 */
public class DetallePedido {

    private final ProductoId productoId;
    private final String nombreProducto;
    private final int cantidad;
    private final Dinero precioUnitario;
    private final Dinero subtotal;

    public DetallePedido(ProductoId productoId, String nombreProducto,
                          int cantidad, Dinero precioUnitario) {
        this.productoId      = Objects.requireNonNull(productoId, "ProductoId no puede ser nulo");
        this.nombreProducto  = Objects.requireNonNull(nombreProducto, "Nombre no puede ser nulo");
        this.precioUnitario  = Objects.requireNonNull(precioUnitario, "Precio no puede ser nulo");

        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        this.cantidad = cantidad;
        this.subtotal = precioUnitario.multiplicar(cantidad);
    }

    public static DetallePedido crear(ProductoId productoId, String nombreProducto,
                                       int cantidad, Dinero precioUnitario) {
        return new DetallePedido(productoId, nombreProducto, cantidad, precioUnitario);
    }

    public ProductoId getProductoId()      { return productoId; }
    public String getNombreProducto()      { return nombreProducto; }
    public int getCantidad()               { return cantidad; }
    public Dinero getPrecioUnitario()      { return precioUnitario; }
    public Dinero getSubtotal()            { return subtotal; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DetallePedido d)) return false;
        return Objects.equals(productoId, d.productoId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(productoId);
    }
}
