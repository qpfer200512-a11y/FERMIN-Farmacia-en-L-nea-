package com.delivery.farmacia.application.dto.response;

import java.time.LocalDateTime;
import java.util.UUID;

public class ClienteResponse {

    private UUID id;
    private String nombre;
    private String apellido;
    private String nombreCompleto;
    private String email;
    private String telefono;
    private String direccionPrincipal;
    private boolean activo;
    private LocalDateTime fechaRegistro;

    private ClienteResponse() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ClienteResponse r = new ClienteResponse();

        public Builder id(UUID id)                          { r.id = id; return this; }
        public Builder nombre(String nombre)                { r.nombre = nombre; return this; }
        public Builder apellido(String apellido)            { r.apellido = apellido; return this; }
        public Builder nombreCompleto(String nc)            { r.nombreCompleto = nc; return this; }
        public Builder email(String email)                  { r.email = email; return this; }
        public Builder telefono(String telefono)            { r.telefono = telefono; return this; }
        public Builder direccionPrincipal(String dir)       { r.direccionPrincipal = dir; return this; }
        public Builder activo(boolean activo)               { r.activo = activo; return this; }
        public Builder fechaRegistro(LocalDateTime fecha)   { r.fechaRegistro = fecha; return this; }
        public ClienteResponse build()                      { return r; }
    }

    public UUID getId()                     { return id; }
    public String getNombre()               { return nombre; }
    public String getApellido()             { return apellido; }
    public String getNombreCompleto()       { return nombreCompleto; }
    public String getEmail()                { return email; }
    public String getTelefono()             { return telefono; }
    public String getDireccionPrincipal()   { return direccionPrincipal; }
    public boolean isActivo()               { return activo; }
    public LocalDateTime getFechaRegistro() { return fechaRegistro; }
}
