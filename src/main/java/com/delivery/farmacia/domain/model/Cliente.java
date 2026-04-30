package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Entidad de dominio Cliente.
 * Representa al cliente que realiza pedidos de delivery.
 */
public class Cliente {

    private final ClienteId id;
    private String nombre;
    private String apellido;
    private Email email;
    private Telefono telefono;
    private final List<Direccion> direcciones;
    private Direccion direccionPrincipal;
    private boolean activo;
    private final LocalDateTime fechaRegistro;

    public Cliente(ClienteId id, String nombre, String apellido,
                   Email email, Telefono telefono,
                   List<Direccion> direcciones, Direccion direccionPrincipal,
                   boolean activo, LocalDateTime fechaRegistro) {
        this.id                 = Objects.requireNonNull(id, "ClienteId no puede ser nulo");
        this.email              = Objects.requireNonNull(email, "Email no puede ser nulo");
        this.setNombre(nombre);
        this.setApellido(apellido);
        this.telefono           = telefono;
        this.direcciones        = new ArrayList<>(direcciones != null ? direcciones : List.of());
        this.direccionPrincipal = direccionPrincipal;
        this.activo             = activo;
        this.fechaRegistro      = fechaRegistro != null ? fechaRegistro : LocalDateTime.now();
    }

    // Factory method — registrar nuevo cliente
    public static Cliente registrar(String nombre, String apellido,
                                     Email email, Telefono telefono,
                                     Direccion direccionPrincipal) {
        List<Direccion> dirs = new ArrayList<>();
        if (direccionPrincipal != null) dirs.add(direccionPrincipal);

        return new Cliente(
                ClienteId.generate(), nombre, apellido,
                email, telefono, dirs, direccionPrincipal,
                true, LocalDateTime.now()
        );
    }

    // ── Comportamientos de negocio ─────────────────────────────────────────

    public void agregarDireccion(Direccion direccion) {
        Objects.requireNonNull(direccion, "La dirección no puede ser nula");
        if (!this.direcciones.contains(direccion)) {
            this.direcciones.add(direccion);
        }
    }

    public void cambiarDireccionPrincipal(Direccion direccion) {
        Objects.requireNonNull(direccion, "La dirección principal no puede ser nula");
        if (!this.direcciones.contains(direccion)) {
            this.direcciones.add(direccion);
        }
        this.direccionPrincipal = direccion;
    }

    public void actualizarDatos(String nombre, String apellido, Telefono telefono) {
        this.setNombre(nombre);
        this.setApellido(apellido);
        this.telefono = telefono;
    }

    public void activar()    { this.activo = true; }
    public void desactivar() { this.activo = false; }

    public String nombreCompleto() {
        return nombre + " " + apellido;
    }

    // ── Validaciones privadas ──────────────────────────────────────────────

    private void setNombre(String nombre) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío");
        }
        this.nombre = nombre.trim();
    }

    private void setApellido(String apellido) {
        if (apellido == null || apellido.isBlank()) {
            throw new IllegalArgumentException("El apellido del cliente no puede estar vacío");
        }
        this.apellido = apellido.trim();
    }

    // ── Getters ────────────────────────────────────────────────────────────

    public ClienteId getId()                   { return id; }
    public String getNombre()                  { return nombre; }
    public String getApellido()                { return apellido; }
    public Email getEmail()                    { return email; }
    public Telefono getTelefono()              { return telefono; }
    public List<Direccion> getDirecciones()    { return Collections.unmodifiableList(direcciones); }
    public Direccion getDireccionPrincipal()   { return direccionPrincipal; }
    public boolean isActivo()                  { return activo; }
    public LocalDateTime getFechaRegistro()    { return fechaRegistro; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente c)) return false;
        return Objects.equals(id, c.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Cliente{id=%s, nombre='%s', email='%s'}"
                .formatted(id, nombreCompleto(), email);
    }
}
