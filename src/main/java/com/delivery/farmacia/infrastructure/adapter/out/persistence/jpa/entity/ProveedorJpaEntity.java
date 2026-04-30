package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "proveedores", indexes = {
        @Index(name = "idx_proveedor_ruc",    columnList = "ruc", unique = true),
        @Index(name = "idx_proveedor_activo", columnList = "activo")
})
public class ProveedorJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "razon_social", nullable = false, length = 200)
    private String razonSocial;

    @Column(name = "ruc", nullable = false, unique = true, length = 11)
    private String ruc;

    @Column(name = "email", nullable = false, length = 150)
    private String email;

    @Column(name = "telefono", length = 20)
    private String telefono;

    @Column(name = "dir_calle",     length = 200)
    private String dirCalle;

    @Column(name = "dir_numero",    length = 20)
    private String dirNumero;

    @Column(name = "dir_distrito",  length = 100)
    private String dirDistrito;

    @Column(name = "dir_ciudad",    length = 100)
    private String dirCiudad;

    @Column(name = "dir_referencia", length = 300)
    private String dirReferencia;

    @Column(name = "contacto_nombre", length = 150)
    private String contactoNombre;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ProveedorJpaEntity() {}

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters y Setters
    public UUID getId()                      { return id; }
    public void setId(UUID id)               { this.id = id; }

    public String getRazonSocial()           { return razonSocial; }
    public void setRazonSocial(String r)     { this.razonSocial = r; }

    public String getRuc()                   { return ruc; }
    public void setRuc(String ruc)           { this.ruc = ruc; }

    public String getEmail()                 { return email; }
    public void setEmail(String e)           { this.email = e; }

    public String getTelefono()              { return telefono; }
    public void setTelefono(String t)        { this.telefono = t; }

    public String getDirCalle()              { return dirCalle; }
    public void setDirCalle(String d)        { this.dirCalle = d; }

    public String getDirNumero()             { return dirNumero; }
    public void setDirNumero(String d)       { this.dirNumero = d; }

    public String getDirDistrito()           { return dirDistrito; }
    public void setDirDistrito(String d)     { this.dirDistrito = d; }

    public String getDirCiudad()             { return dirCiudad; }
    public void setDirCiudad(String d)       { this.dirCiudad = d; }

    public String getDirReferencia()         { return dirReferencia; }
    public void setDirReferencia(String d)   { this.dirReferencia = d; }

    public String getContactoNombre()        { return contactoNombre; }
    public void setContactoNombre(String c)  { this.contactoNombre = c; }

    public boolean isActivo()                { return activo; }
    public void setActivo(boolean a)         { this.activo = a; }

    public LocalDateTime getCreatedAt()      { return createdAt; }
    public void setCreatedAt(LocalDateTime c) { this.createdAt = c; }

    public LocalDateTime getUpdatedAt()      { return updatedAt; }
    public void setUpdatedAt(LocalDateTime u) { this.updatedAt = u; }
}
