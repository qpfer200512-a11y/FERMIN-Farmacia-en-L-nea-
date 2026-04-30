package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.Email;
import com.delivery.farmacia.domain.model.valueobjects.UsuarioId;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Usuario {
    private final UsuarioId id;
    private final Email email;
    private String passwordHash;
    private boolean enabled;
    private final Set<Rol> roles;

    public Usuario(UsuarioId id, Email email, String passwordHash, boolean enabled, Set<Rol> roles) {
        this.id = Objects.requireNonNull(id, "UsuarioId no puede ser nulo");
        this.email = Objects.requireNonNull(email, "Email no puede ser nulo");
        setPasswordHash(passwordHash);
        this.enabled = enabled;
        this.roles = new HashSet<>(roles != null ? roles : Set.of());
    }

    public static Usuario create(Email email, String passwordHash, Set<Rol> roles) {
        return new Usuario(UsuarioId.generate(), email, passwordHash, true, roles);
    }

    public UsuarioId getId() {
        return id;
    }

    public Email getEmail() {
        return email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public Set<Rol> getRoles() {
        return Collections.unmodifiableSet(roles);
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("Password hash requerido");
        this.passwordHash = passwordHash;
    }

    public void replaceRoles(Set<Rol> roles) {
        this.roles.clear();
        this.roles.addAll(roles != null ? roles : Set.of());
    }
}

