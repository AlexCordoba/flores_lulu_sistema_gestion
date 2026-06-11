package com.mycompany.flowers_lulu.modelo;

import java.math.BigDecimal;

public class DetalleVenta {

    private int        idDetalle;
    private int        idVenta;
    private int        idProducto;
    private String     nombreProducto;
    private int        cantidad;
    private BigDecimal precioUnitario;
    private BigDecimal subtotal;

    public DetalleVenta() {}

    public DetalleVenta(int idProducto, String nombreProducto,
                        int cantidad, BigDecimal precioUnitario) {
        this.idProducto     = idProducto;
        this.nombreProducto = nombreProducto;
        this.cantidad       = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal       = precioUnitario.multiply(new BigDecimal(cantidad));
    }

    private void recalcularSubtotal() {
        if (precioUnitario != null && cantidad > 0) {
            this.subtotal = precioUnitario.multiply(new BigDecimal(cantidad));
        }
    }

    // -------- Getters y Setters --------

    public int getIdDetalle()                               { return idDetalle; }
    public void setIdDetalle(int idDetalle)                 { this.idDetalle = idDetalle; }

    public int getIdVenta()                                 { return idVenta; }
    public void setIdVenta(int idVenta)                     { this.idVenta = idVenta; }

    public int getIdProducto()                              { return idProducto; }
    public void setIdProducto(int idProducto)               { this.idProducto = idProducto; }

    public String getNombreProducto()                       { return nombreProducto; }
    public void setNombreProducto(String np)                { this.nombreProducto = np; }

    public int getCantidad()                                { return cantidad; }
    public void setCantidad(int cantidad) {
        this.cantidad = cantidad;
        recalcularSubtotal();
    }

    public BigDecimal getPrecioUnitario()                   { return precioUnitario; }
    public void setPrecioUnitario(BigDecimal pu) {
        this.precioUnitario = pu;
        recalcularSubtotal();
    }

    public BigDecimal getSubtotal()                         { return subtotal; }
    public void setSubtotal(BigDecimal subtotal)            { this.subtotal = subtotal; }
}
