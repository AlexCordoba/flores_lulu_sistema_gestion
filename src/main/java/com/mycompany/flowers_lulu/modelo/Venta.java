package com.mycompany.flowers_lulu.modelo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Venta {

    private int           idVenta;
    private int           idCliente;
    private String        nombreCliente;
    private LocalDateTime fechaVenta;
    private BigDecimal    subtotal;
    private BigDecimal    descuento;
    private BigDecimal    total;
    private String        metodoPago;
    private String        estado;
    private List<DetalleVenta> detalles;

    public Venta() {
        this.detalles   = new ArrayList<>();
        this.subtotal   = BigDecimal.ZERO;
        this.descuento  = BigDecimal.ZERO;
        this.total      = BigDecimal.ZERO;
        this.metodoPago = "EFECTIVO";
        this.estado     = "COMPLETADA";
    }

    public void agregarDetalle(DetalleVenta detalle) {
        this.detalles.add(detalle);
        recalcularTotales();
    }

    public void recalcularTotales() {
        this.subtotal = detalles.stream()
                .map(DetalleVenta::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        this.total = this.subtotal.subtract(
                descuento == null ? BigDecimal.ZERO : descuento);
    }

    // -------- Getters y Setters --------

    public int getIdVenta()                              { return idVenta; }
    public void setIdVenta(int idVenta)                  { this.idVenta = idVenta; }

    public int getIdCliente()                            { return idCliente; }
    public void setIdCliente(int idCliente)              { this.idCliente = idCliente; }

    public String getNombreCliente()                     { return nombreCliente; }
    public void setNombreCliente(String nc)              { this.nombreCliente = nc; }

    public LocalDateTime getFechaVenta()                 { return fechaVenta; }
    public void setFechaVenta(LocalDateTime fv)          { this.fechaVenta = fv; }

    public BigDecimal getSubtotal()                      { return subtotal; }
    public void setSubtotal(BigDecimal subtotal)         { this.subtotal = subtotal; }

    public BigDecimal getDescuento()                     { return descuento; }
    public void setDescuento(BigDecimal descuento)       { this.descuento = descuento; }

    public BigDecimal getTotal()                         { return total; }
    public void setTotal(BigDecimal total)               { this.total = total; }

    public String getMetodoPago()                        { return metodoPago; }
    public void setMetodoPago(String metodoPago)         { this.metodoPago = metodoPago; }

    public String getEstado()                            { return estado; }
    public void setEstado(String estado)                 { this.estado = estado; }

    public List<DetalleVenta> getDetalles()              { return detalles; }
    public void setDetalles(List<DetalleVenta> detalles) { this.detalles = detalles; }
}
