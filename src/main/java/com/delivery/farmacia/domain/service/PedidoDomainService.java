package com.delivery.farmacia.domain.service;

import com.delivery.farmacia.domain.model.DetallePedido;
import com.delivery.farmacia.domain.model.Pedido;
import com.delivery.farmacia.domain.model.Producto;
import com.delivery.farmacia.domain.model.valueobjects.Dinero;
import com.delivery.farmacia.shared.annotation.DomainService;
import com.delivery.farmacia.shared.exception.BusinessException;
import com.delivery.farmacia.shared.exception.ErrorCode;

import java.math.BigDecimal;
import java.util.List;

/**
 * Servicio de dominio para la lógica de negocio de pedidos.
 * Contiene reglas de negocio que involucran múltiples entidades.
 * No tiene dependencias de infraestructura.
 */
@DomainService
public class PedidoDomainService {

    private static final Dinero MONTO_MINIMO_DELIVERY = Dinero.of(20.00);
    private static final Dinero COSTO_DELIVERY_BASE   = Dinero.of(5.00);
    private static final Dinero COSTO_DELIVERY_LEJOS  = Dinero.of(10.00);
    private static final Dinero MONTO_DELIVERY_GRATIS = Dinero.of(100.00);

    /**
     * Valida que todos los productos del pedido estén disponibles.
     * Lanza excepción si alguno no cumple las condiciones.
     */
    public void validarDisponibilidadProductos(List<Producto> productos,
                                                List<DetallePedido> detalles) {
        for (DetallePedido detalle : detalles) {
            Producto producto = productos.stream()
                    .filter(p -> p.getId().equals(detalle.getProductoId()))
                    .findFirst()
                    .orElseThrow(() -> new BusinessException(
                            ErrorCode.PRODUCTO_NO_ENCONTRADO,
                            "Producto no encontrado: " + detalle.getProductoId()));

            if (!producto.isActivo()) {
                throw new BusinessException(ErrorCode.PRODUCTO_INACTIVO,
                        "El producto '" + producto.getNombre() + "' no está disponible");
            }

            if (producto.estaVencido()) {
                throw new BusinessException(ErrorCode.PRODUCTO_VENCIDO,
                        "El producto '" + producto.getNombre() + "' está vencido");
            }

            if (producto.getStockActual() < detalle.getCantidad()) {
                throw new BusinessException(ErrorCode.STOCK_INSUFICIENTE,
                        "Stock insuficiente para '%s'. Disponible: %d, Solicitado: %d"
                                .formatted(producto.getNombre(),
                                        producto.getStockActual(),
                                        detalle.getCantidad()));
            }
        }
    }

    /**
     * Calcula el costo de delivery según el monto total del pedido.
     * Delivery gratis para pedidos mayores a S/. 100.
     */
    public Dinero calcularCostoDelivery(Dinero subtotalProductos, boolean zonaLejana) {
        // Delivery gratis si supera el monto mínimo
        if (subtotalProductos.esMayorQue(MONTO_DELIVERY_GRATIS) ||
                subtotalProductos.esIgualA(MONTO_DELIVERY_GRATIS)) {
            return Dinero.cero();
        }
        return zonaLejana ? COSTO_DELIVERY_LEJOS : COSTO_DELIVERY_BASE;
    }

    /**
     * Valida que el monto del pedido supere el mínimo requerido.
     */
    public void validarMontoMinimo(Dinero subtotal) {
        if (subtotal.esMenorQue(MONTO_MINIMO_DELIVERY)) {
            throw new BusinessException(ErrorCode.MONTO_MINIMO_NO_ALCANZADO,
                    "El monto mínimo para delivery es " + MONTO_MINIMO_DELIVERY +
                            ". Monto actual: " + subtotal);
        }
    }

    /**
     * Calcula el subtotal de los detalles del pedido.
     */
    public Dinero calcularSubtotal(List<DetallePedido> detalles) {
        return detalles.stream()
                .map(DetallePedido::getSubtotal)
                .reduce(Dinero.cero(), Dinero::sumar);
    }

    /**
     * Reduce el stock de los productos involucrados en el pedido.
     */
    public void procesarStockParaPedido(List<Producto> productos,
                                         List<DetallePedido> detalles) {
        for (DetallePedido detalle : detalles) {
            productos.stream()
                    .filter(p -> p.getId().equals(detalle.getProductoId()))
                    .findFirst()
                    .ifPresent(p -> p.reducirStock(detalle.getCantidad()));
        }
    }

    /**
     * Restaura el stock de los productos cuando se cancela un pedido.
     */
    public void restaurarStockPorCancelacion(List<Producto> productos,
                                              List<DetallePedido> detalles) {
        for (DetallePedido detalle : detalles) {
            productos.stream()
                    .filter(p -> p.getId().equals(detalle.getProductoId()))
                    .findFirst()
                    .ifPresent(p -> p.reponerStock(detalle.getCantidad()));
        }
    }
}
