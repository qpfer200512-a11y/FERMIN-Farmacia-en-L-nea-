package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.*;

import java.util.Objects;

/**
 * Entidad de dominio Proveedor.
 * Representa al proveedor que abastece los productos farmacéuticos.
 */
public class Proveedor {

    private final ProveedorId id;
    private String razonSocial;
    private String ruc;
    private Email email;
    private Telefono telefono;
    private Direccion direccion;
    private String contactoNombre;
    private boolean activo;

    public Proveedor(ProveedorId id, String razonSocial, String ruc,
                     Email email, Telefono telefono, Direccion direccion,
                     String contactoNombre, boolean activo) {
        this.id             = Objects.requireNonNull(id, "ProveedorId no puede ser nulo");
        this.email          = Objects.requireNonNull(email, "Email no puede ser nulo");
        this.setRazonSocial(razonSocial);
        this.setRuc(ruc);
        this.telefono       = telefono;
        this.direccion      = direccion;
        this.contactoNombre = contactoNombre;
        this.activo         = activo;
    }

    public static Proveedor crear(String razonSocial, String ruc,
                                   Email email, Telefono telefono,
                                   Direccion direccion, String contactoNombre) {
        return new Proveedor(
                ProveedorId.generate(), razonSocial, ruc,
                email, telefono, direccion, contactoNombre, true
        );
    }

    public void actualizar(String razonSocial, Email email,
                            Telefono telefono, Direccion direccion,
                            String contactoNombre) {
        this.setRazonSocial(razonSocial);
        this.email          = Objects.requireNonNull(email, "Email no puede ser nulo");
        this.telefono       = telefono;
        this.direccion      = direccion;
        this.contactoNombre = contactoNombre;
    }

    public void activar()    { this.activo = true; }
    public void desactivar() { this.activo = false; }

    private void setRazonSocial(String razonSocial) {
        if (razonSocial == null || razonSocial.isBlank()) {
            throw new IllegalArgumentException("La razón social no puede estar vacía");
        }
        this.razonSocial = razonSocial.trim();
    }

    private void setRuc(String ruc) {
        if (ruc == null || ruc.isBlank()) {
            throw new IllegalArgumentException("El RUC no puede estar vacío");
        }
        if (!ruc.matches("\\d{11}")) {
            throw new IllegalArgumentException("El RUC debe tener exactamente 11 dígitos");
        }
        this.ruc = ruc;
    }

    public ProveedorId getId()          { return id; }
    public String getRazonSocial()      { return razonSocial; }
    public String getRuc()              { return ruc; }
    public Email getEmail()             { return email; }
    public Telefono getTelefono()       { return telefono; }
    public Direccion getDireccion()     { return direccion; }
    public String getContactoNombre()   { return contactoNombre; }
    public boolean isActivo()           { return activo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Proveedor p)) return false;
        return Objects.equals(id, p.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Proveedor{id=%s, razonSocial='%s', ruc='%s'}"
                .formatted(id, razonSocial, ruc);
    }
}
