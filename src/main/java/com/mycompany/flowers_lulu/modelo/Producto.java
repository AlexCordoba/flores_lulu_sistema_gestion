package com.mycompany.flowers_lulu.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

public class Producto {

    private int         idProducto;
    private String      nombre;
    private String      tipo;
    private String      descripcion;
    private BigDecimal  precioCompra;
    private BigDecimal  precioVenta;
    private String      imagenUrl;
    private boolean     activo;
    private LocalDateTime fechaCreacion;

    public Producto() {}

    public Producto(String nombre, String tipo, String descripcion,
                    BigDecimal precioCompra, BigDecimal precioVenta) {
        this.nombre       = nombre;
        this.tipo         = tipo;
        this.descripcion  = descripcion;
        this.precioCompra = precioCompra;
        this.precioVenta  = precioVenta;
        this.activo       = true;
    }

    // Calcula el margen de utilidad en porcentaje
    public BigDecimal calcularMargenUtilidad() {
        if (precioCompra == null || precioCompra.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return precioVenta.subtract(precioCompra)
                .divide(precioCompra, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"))
                .setScale(2, RoundingMode.HALF_UP);
    }

    // -------- Getters y Setters --------

    public int getIdProducto()                          { return idProducto; }
    public void setIdProducto(int idProducto)           { this.idProducto = idProducto; }

    public String getNombre()                           { return nombre; }
    public void setNombre(String nombre)                { this.nombre = nombre; }

    public String getTipo()                             { return tipo; }
    public void setTipo(String tipo)                    { this.tipo = tipo; }

    public String getDescripcion()                      { return descripcion; }
    public void setDescripcion(String descripcion)      { this.descripcion = descripcion; }

    public BigDecimal getPrecioCompra()                 { return precioCompra; }
    public void setPrecioCompra(BigDecimal precioCompra){ this.precioCompra = precioCompra; }

    public BigDecimal getPrecioVenta()                  { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta)  { this.precioVenta = precioVenta; }

    public String getImagenUrl()                        { return imagenUrl; }
    public void setImagenUrl(String imagenUrl)          { this.imagenUrl = imagenUrl; }

    public boolean isActivo()                           { return activo; }
    public void setActivo(boolean activo)               { this.activo = activo; }

    public LocalDateTime getFechaCreacion()             { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fc)      { this.fechaCreacion = fc; }

    @Override
    public String toString() { return nombre; }
}
