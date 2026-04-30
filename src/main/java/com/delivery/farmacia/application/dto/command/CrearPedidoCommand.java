package com.delivery.farmacia.application.dto.command;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.util.List;
import java.util.UUID;

public class CrearPedidoCommand {

    @NotNull(message = "El cliente es obligatorio")
    private UUID clienteId;

    @NotBlank(message = "La calle de entrega es obligatoria")
    private String calleEntrega;

    private String numeroEntrega;

    @NotBlank(message = "El distrito de entrega es obligatorio")
    private String distritoEntrega;

    @NotBlank(message = "La ciudad de entrega es obligatoria")
    private String ciudadEntrega;

    private String referenciaEntrega;

    @NotEmpty(message = "El pedido debe tener al menos un producto")
    @Valid
    private List<ItemPedidoCommand> items;

    private String notasAdicionales;

    private boolean zonaLejana;

    // ── Inner class ────────────────────────────────────────────────────────
    public static class ItemPedidoCommand {

        @NotNull(message = "El producto es obligatorio")
        private UUID productoId;

        @NotNull(message = "La cantidad es obligatoria")
        @Min(value = 1, message = "La cantidad mínima es 1")
        @Max(value = 100, message = "La cantidad máxima es 100 por producto")
        private Integer cantidad;

        public UUID getProductoId()         { return productoId; }
        public void setProductoId(UUID p)   { this.productoId = p; }

        public Integer getCantidad()        { return cantidad; }
        public void setCantidad(Integer c)  { this.cantidad = c; }
    }

    // Getters y Setters
    public UUID getClienteId()              { return clienteId; }
    public void setClienteId(UUID c)        { this.clienteId = c; }

    public String getCalleEntrega()         { return calleEntrega; }
    public void setCalleEntrega(String c)   { this.calleEntrega = c; }

    public String getNumeroEntrega()        { return numeroEntrega; }
    public void setNumeroEntrega(String n)  { this.numeroEntrega = n; }

    public String getDistritoEntrega()      { return distritoEntrega; }
    public void setDistritoEntrega(String d) { this.distritoEntrega = d; }

    public String getCiudadEntrega()        { return ciudadEntrega; }
    public void setCiudadEntrega(String c)  { this.ciudadEntrega = c; }

    public String getReferenciaEntrega()    { return referenciaEntrega; }
    public void setReferenciaEntrega(String r) { this.referenciaEntrega = r; }

    public List<ItemPedidoCommand> getItems()        { return items; }
    public void setItems(List<ItemPedidoCommand> i)  { this.items = i; }

    public String getNotasAdicionales()              { return notasAdicionales; }
    public void setNotasAdicionales(String n)        { this.notasAdicionales = n; }

    public boolean isZonaLejana()                    { return zonaLejana; }
    public void setZonaLejana(boolean z)             { this.zonaLejana = z; }
}
