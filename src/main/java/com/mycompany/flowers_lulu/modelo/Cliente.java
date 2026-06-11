package com.mycompany.flowers_lulu.modelo;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class Cliente {

    private int           idCliente;
    private String        nombre;
    private String        apellido;
    private String        telefono;
    private String        email;
    private String        direccion;
    private LocalDate     fechaCumpleanios;
    private LocalDateTime fechaRegistro;
    private boolean       activo;

    public Cliente() {}

    public Cliente(String nombre, String apellido, String telefono,
                   String email, String direccion) {
        this.nombre    = nombre;
        this.apellido  = apellido;
        this.telefono  = telefono;
        this.email     = email;
        this.direccion = direccion;
        this.activo    = true;
    }

    public String getNombreCompleto() {
        return nombre + " " + apellido;
    }

    // -------- Getters y Setters --------

    public int getIdCliente()                            { return idCliente; }
    public void setIdCliente(int idCliente)              { this.idCliente = idCliente; }

    public String getNombre()                            { return nombre; }
    public void setNombre(String nombre)                 { this.nombre = nombre; }

    public String getApellido()                          { return apellido; }
    public void setApellido(String apellido)             { this.apellido = apellido; }

    public String getTelefono()                          { return telefono; }
    public void setTelefono(String telefono)             { this.telefono = telefono; }

    public String getEmail()                             { return email; }
    public void setEmail(String email)                   { this.email = email; }

    public String getDireccion()                         { return direccion; }
    public void setDireccion(String direccion)           { this.direccion = direccion; }

    public LocalDate getFechaCumpleanios()               { return fechaCumpleanios; }
    public void setFechaCumpleanios(LocalDate fc)        { this.fechaCumpleanios = fc; }

    public LocalDateTime getFechaRegistro()              { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fr)       { this.fechaRegistro = fr; }

    public boolean isActivo()                            { return activo; }
    public void setActivo(boolean activo)                { this.activo = activo; }

    @Override
    public String toString() { return getNombreCompleto(); }
}
