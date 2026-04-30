package com.delivery.farmacia.infrastructure.adapter.out.persistence.jpa.entity;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "clientes", indexes = {
        @Index(name = "idx_cliente_email",  columnList = "email", unique = true),
        @Index(name = "idx_cliente_activo", columnList = "activo")
})
public class ClienteJpaEntity {

    @Id
    @Column(name = "id", updatable = false, nullable = false)
    private UUID id;

    @Column(name = "nombre", nullable = false, length = 100)
    private String nombre;

    @Column(name = "apellido", nullable = false, length = 100)
    private String apellido;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "telefono", length = 20)
    private String telefono;

    // Dirección principal aplanada en columnas
    @Column(name = "dir_calle", length = 200)
    private String dirCalle;

    @Column(name = "dir_numero", length = 20)
    private String dirNumero;

    @Column(name = "dir_distrito", length = 100)
    private String dirDistrito;

    @Column(name = "dir_ciudad", length = 100)
    private String dirCiudad;

    @Column(name = "dir_referencia", length = 300)
    private String dirReferencia;

    @Column(name = "activo", nullable = false)
    private boolean activo = true;

    @Column(name = "fecha_registro", nullable = false, updatable = false)
    private LocalDateTime fechaRegistro;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    public ClienteJpaEntity() {}

    @PrePersist
    public void prePersist() {
        this.fechaRegistro = LocalDateTime.now();
        this.updatedAt     = LocalDateTime.now();
    }

    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // Getters y Setters
    public UUID getId()                 { return id; }
    public void setId(UUID id)          { this.id = id; }

    public String getNombre()           { return nombre; }
    public void setNombre(String n)     { this.nombre = n; }

    public String getApellido()         { return apellido; }
    public void setApellido(String a)   { this.apellido = a; }

    public String getEmail()            { return email; }
    public void setEmail(String e)      { this.email = e; }

    public String getTelefono()         { return telefono; }
    public void setTelefono(String t)   { this.telefono = t; }

    public String getDirCalle()         { return dirCalle; }
    public void setDirCalle(String d)   { this.dirCalle = d; }

    public String getDirNumero()        { return dirNumero; }
    public void setDirNumero(String d)  { this.dirNumero = d; }

    public String getDirDistrito()      { return dirDistrito; }
    public void setDirDistrito(String d) { this.dirDistrito = d; }

    public String getDirCiudad()        { return dirCiudad; }
    public void setDirCiudad(String d)  { this.dirCiudad = d; }

    public String getDirReferencia()    { return dirReferencia; }
    public void setDirReferencia(String d) { this.dirReferencia = d; }

    public boolean isActivo()           { return activo; }
    public void setActivo(boolean a)    { this.activo = a; }

    public LocalDateTime getFechaRegistro()      { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime f) { this.fechaRegistro = f; }

    public LocalDateTime getUpdatedAt()          { return updatedAt; }
    public void setUpdatedAt(LocalDateTime u)    { this.updatedAt = u; }
}
