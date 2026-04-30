package com.delivery.farmacia.domain.model.valueobjects;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

public record Dinero(BigDecimal valor) {

    public Dinero {
        Objects.requireNonNull(valor, "El valor monetario no puede ser nulo");
        if (valor.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("El valor monetario no puede ser negativo");
        }
        valor = valor.setScale(2, RoundingMode.HALF_UP);
    }

    public static Dinero of(BigDecimal valor) {
        return new Dinero(valor);
    }

    public static Dinero of(double valor) {
        return new Dinero(BigDecimal.valueOf(valor));
    }

    public static Dinero cero() {
        return new Dinero(BigDecimal.ZERO);
    }

    public Dinero sumar(Dinero otro) {
        return new Dinero(this.valor.add(otro.valor));
    }

    public Dinero restar(Dinero otro) {
        return new Dinero(this.valor.subtract(otro.valor));
    }

    public Dinero multiplicar(int cantidad) {
        return new Dinero(this.valor.multiply(BigDecimal.valueOf(cantidad)));
    }

    public boolean esMayorQue(Dinero otro) {
        return this.valor.compareTo(otro.valor) > 0;
    }

    public boolean esMenorQue(Dinero otro) {
        return this.valor.compareTo(otro.valor) < 0;
    }

    public boolean esIgualA(Dinero otro) {
        return this.valor.compareTo(otro.valor) == 0;
    }

    @Override
    public String toString() {
        return "S/. " + valor.toPlainString();
    }
}
