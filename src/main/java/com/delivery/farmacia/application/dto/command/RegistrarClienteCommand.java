package com.delivery.farmacia.application.dto.command;

import jakarta.validation.constraints.*;

public class RegistrarClienteCommand {

    @NotBlank(message = "El nombre es obligatorio")
    @Size(max = 100, message = "El nombre no puede exceder 100 caracteres")
    private String nombre;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(max = 100, message = "El apellido no puede exceder 100 caracteres")
    private String apellido;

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

    // Getters y Setters
    public String getNombre()           { return nombre; }
    public void setNombre(String n)     { this.nombre = n; }

    public String getApellido()         { return apellido; }
    public void setApellido(String a)   { this.apellido = a; }

    public String getEmail()            { return email; }
    public void setEmail(String e)      { this.email = e; }

    public String getTelefono()         { return telefono; }
    public void setTelefono(String t)   { this.telefono = t; }

    public String getCalle()            { return calle; }
    public void setCalle(String c)      { this.calle = c; }

    public String getNumero()           { return numero; }
    public void setNumero(String n)     { this.numero = n; }

    public String getDistrito()         { return distrito; }
    public void setDistrito(String d)   { this.distrito = d; }

    public String getCiudad()           { return ciudad; }
    public void setCiudad(String c)     { this.ciudad = c; }

    public String getReferencia()       { return referencia; }
    public void setReferencia(String r) { this.referencia = r; }
}
