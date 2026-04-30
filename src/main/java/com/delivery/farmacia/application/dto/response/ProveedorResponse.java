package com.delivery.farmacia.application.dto.response;

import java.util.UUID;

public class ProveedorResponse {

    private UUID id;
    private String razonSocial;
    private String ruc;
    private String email;
    private String telefono;
    private String direccion;
    private String contactoNombre;
    private boolean activo;

    private ProveedorResponse() {}

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private final ProveedorResponse r = new ProveedorResponse();

        public Builder id(UUID id)                  { r.id = id; return this; }
        public Builder razonSocial(String rs)       { r.razonSocial = rs; return this; }
        public Builder ruc(String ruc)              { r.ruc = ruc; return this; }
        public Builder email(String email)          { r.email = email; return this; }
        public Builder telefono(String tel)         { r.telefono = tel; return this; }
        public Builder direccion(String dir)        { r.direccion = dir; return this; }
        public Builder contactoNombre(String cn)    { r.contactoNombre = cn; return this; }
        public Builder activo(boolean activo)       { r.activo = activo; return this; }
        public ProveedorResponse build()            { return r; }
    }

    public UUID getId()             { return id; }
    public String getRazonSocial()  { return razonSocial; }
    public String getRuc()          { return ruc; }
    public String getEmail()        { return email; }
    public String getTelefono()     { return telefono; }
    public String getDireccion()    { return direccion; }
    public String getContactoNombre() { return contactoNombre; }
    public boolean isActivo()       { return activo; }
}
