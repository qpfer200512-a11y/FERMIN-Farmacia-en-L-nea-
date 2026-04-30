package com.delivery.farmacia.application.dto.command;

import jakarta.validation.constraints.*;

public class RegistrarProveedorCommand {

    @NotBlank(message = "La razón social es obligatoria")
    @Size(max = 200, message = "La razón social no puede exceder 200 caracteres")
    private String razonSocial;

    @NotBlank(message = "El RUC es obligatorio")
    @Pattern(regexp = "\\d{11}", message = "El RUC debe tener exactamente 11 dígitos")
    private String ruc;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "El formato del email no es válido")
    private String email;

    @NotBlank(message = "El teléfono es obligatorio")
    private String telefono;

    @NotBlank(message = "La calle es obligatoria")
    private String calle;

    private String numero;

    @NotBlank(message = "El distrito es obligatorio")
    private String distrito;

    @NotBlank(message = "La ciudad es obligatoria")
    private String ciudad;

    private String referencia;

    @Size(max = 100, message = "El nombre de contacto no puede exceder 100 caracteres")
    private String contactoNombre;

    // Getters y Setters
    public String getRazonSocial()          { return razonSocial; }
    public void setRazonSocial(String r)    { this.razonSocial = r; }

    public String getRuc()                  { return ruc; }
    public void setRuc(String r)            { this.ruc = r; }

    public String getEmail()                { return email; }
    public void setEmail(String e)          { this.email = e; }

    public String getTelefono()             { return telefono; }
    public void setTelefono(String t)       { this.telefono = t; }

    public String getCalle()                { return calle; }
    public void setCalle(String c)          { this.calle = c; }

    public String getNumero()               { return numero; }
    public void setNumero(String n)         { this.numero = n; }

    public String getDistrito()             { return distrito; }
    public void setDistrito(String d)       { this.distrito = d; }

    public String getCiudad()               { return ciudad; }
    public void setCiudad(String c)         { this.ciudad = c; }

    public String getReferencia()           { return referencia; }
    public void setReferencia(String r)     { this.referencia = r; }

    public String getContactoNombre()       { return contactoNombre; }
    public void setContactoNombre(String c) { this.contactoNombre = c; }
}
