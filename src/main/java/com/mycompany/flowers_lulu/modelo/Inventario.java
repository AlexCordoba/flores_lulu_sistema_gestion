package com.mycompany.flowers_lulu.modelo;

import java.time.LocalDateTime;

public class Inventario {

    private int           idInventario;
    private int           idProducto;
    private String        nombreProducto;
    private int           cantidadActual;
    private int           cantidadMinima;
    private LocalDateTime ultimaActualizacion;

    public Inventario() {}

    public Inventario(int idProducto, String nombreProducto,
                      int cantidadActual, int cantidadMinima) {
        this.idProducto     = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidadActual = cantidadActual;
        this.cantidadMinima = cantidadMinima;
    }

    public boolean isBajoStock() {
        return cantidadActual <= cantidadMinima;
    }

    public String getEstadoStock() {
        if (cantidadActual == 0)            return "AGOTADO";
        if (cantidadActual <= cantidadMinima) return "BAJO STOCK";
        return "DISPONIBLE";
    }

    // -------- Getters y Setters --------

    public int getIdInventario()                              { return idInventario; }
    public void setIdInventario(int idInventario)             { this.idInventario = idInventario; }

    public int getIdProducto()                                { return idProducto; }
    public void setIdProducto(int idProducto)                 { this.idProducto = idProducto; }

    public String getNombreProducto()                         { return nombreProducto; }
    public void setNombreProducto(String np)                  { this.nombreProducto = np; }

    public int getCantidadActual()                            { return cantidadActual; }
    public void setCantidadActual(int cantidadActual)         { this.cantidadActual = cantidadActual; }

    public int getCantidadMinima()                            { return cantidadMinima; }
    public void setCantidadMinima(int cantidadMinima)         { this.cantidadMinima = cantidadMinima; }

    public LocalDateTime getUltimaActualizacion()             { return ultimaActualizacion; }
    public void setUltimaActualizacion(LocalDateTime ua)      { this.ultimaActualizacion = ua; }
}
