package com.delivery.farmacia.domain.model;

import com.delivery.farmacia.domain.model.valueobjects.RolId;

import java.util.Collections;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

public class Rol {
    private final RolId id;
    private String name;
    private final Set<Permission> permissions;

    public Rol(RolId id, String name, Set<Permission> permissions) {
        this.id = Objects.requireNonNull(id, "RolId no puede ser nulo");
        setName(name);
        this.permissions = new HashSet<>(permissions != null ? permissions : Set.of());
    }

    public static Rol create(String name, Set<Permission> permissions) {
        return new Rol(RolId.generate(), name, permissions);
    }

    public RolId getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public Set<Permission> getPermissions() {
        return Collections.unmodifiableSet(permissions);
    }

    public void rename(String name) {
        setName(name);
    }

    public void replacePermissions(Set<Permission> next) {
        permissions.clear();
        permissions.addAll(next != null ? next : Set.of());
    }

    private void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("El nombre del rol no puede estar vacío");
        this.name = name.trim().toUpperCase();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Rol rol)) return false;
        return Objects.equals(id, rol.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}

