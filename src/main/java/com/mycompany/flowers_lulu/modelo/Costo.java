package com.mycompany.flowers_lulu.modelo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public class Costo {

    private int           idCosto;
    private String        descripcion;
    private String        tipoCosto;
    private BigDecimal    monto;
    private LocalDate     fechaCosto;
    private String        observaciones;
    private LocalDateTime fechaRegistro;

    public Costo() {}

    public Costo(String descripcion, String tipoCosto,
                 BigDecimal monto, LocalDate fechaCosto) {
        this.descripcion = descripcion;
        this.tipoCosto   = tipoCosto;
        this.monto       = monto;
        this.fechaCosto  = fechaCosto;
    }

    // -------- Getters y Setters --------

    public int getIdCosto()                              { return idCosto; }
    public void setIdCosto(int idCosto)                  { this.idCosto = idCosto; }

    public String getDescripcion()                       { return descripcion; }
    public void setDescripcion(String descripcion)       { this.descripcion = descripcion; }

    public String getTipoCosto()                         { return tipoCosto; }
    public void setTipoCosto(String tipoCosto)           { this.tipoCosto = tipoCosto; }

    public BigDecimal getMonto()                         { return monto; }
    public void setMonto(BigDecimal monto)               { this.monto = monto; }

    public LocalDate getFechaCosto()                     { return fechaCosto; }
    public void setFechaCosto(LocalDate fechaCosto)      { this.fechaCosto = fechaCosto; }

    public String getObservaciones()                     { return observaciones; }
    public void setObservaciones(String observaciones)   { this.observaciones = observaciones; }

    public LocalDateTime getFechaRegistro()              { return fechaRegistro; }
    public void setFechaRegistro(LocalDateTime fr)       { this.fechaRegistro = fr; }
}
