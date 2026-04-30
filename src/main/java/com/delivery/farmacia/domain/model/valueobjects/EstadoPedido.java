package com.delivery.farmacia.domain.model.valueobjects;

public enum EstadoPedido {
    PENDIENTE,
    CONFIRMADO,
    EN_PREPARACION,
    EN_CAMINO,
    ENTREGADO,
    CANCELADO;

    public boolean puedeTransicionarA(EstadoPedido nuevoEstado) {
        return switch (this) {
            case PENDIENTE    -> nuevoEstado == CONFIRMADO   || nuevoEstado == CANCELADO;
            case CONFIRMADO   -> nuevoEstado == EN_PREPARACION || nuevoEstado == CANCELADO;
            case EN_PREPARACION -> nuevoEstado == EN_CAMINO  || nuevoEstado == CANCELADO;
            case EN_CAMINO    -> nuevoEstado == ENTREGADO;
            case ENTREGADO, CANCELADO -> false;
        };
    }

    public boolean esFinal() {
        return this == ENTREGADO || this == CANCELADO;
    }

    public boolean esCancelable() {
        return this == PENDIENTE || this == CONFIRMADO || this == EN_PREPARACION;
    }
}
