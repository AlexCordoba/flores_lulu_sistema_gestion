package com.mycompany.flowers_lulu.servicio;

import com.mycompany.flowers_lulu.utilidad.ConexionBD;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Genera reportes de negocio consultando la base de datos directamente.
 * Devuelve resultados como texto formateado o mapas para mostrarse en la vista.
 */
public class ReporteServicio {

    private static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // --------------------------------------------------------------- VENTAS POR PERIODO

    public String generarReporteVentas(LocalDate desde, LocalDate hasta) throws SQLException {
        String sql = "SELECT DATE(v.fecha_venta) AS dia, "
                   + "COUNT(*) AS total_ventas, "
                   + "SUM(v.total) AS ingresos "
                   + "FROM ventas v "
                   + "WHERE DATE(v.fecha_venta) BETWEEN ? AND ? "
                   + "AND v.estado = 'COMPLETADA' "
                   + "GROUP BY DATE(v.fecha_venta) "
                   + "ORDER BY dia";

        StringBuilder sb = new StringBuilder();
        sb.append("=== REPORTE DE VENTAS ===\n");
        sb.append("Periodo: ").append(desde.format(FORMATO_FECHA))
          .append(" - ").append(hasta.format(FORMATO_FECHA)).append("\n");
        sb.append("─".repeat(55)).append("\n");
        sb.append(String.format("%-15s %12s %20s%n", "Fecha", "# Ventas", "Total Ingresos"));
        sb.append("─".repeat(55)).append("\n");

        BigDecimal totalGeneral = BigDecimal.ZERO;
        int ventasTotal = 0;

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    String dia = rs.getDate("dia").toLocalDate().format(FORMATO_FECHA);
                    int cant = rs.getInt("total_ventas");
                    BigDecimal ing = rs.getBigDecimal("ingresos");
                    sb.append(String.format("%-15s %12d %20s%n", dia, cant,
                            "$" + String.format("%,.2f", ing)));
                    totalGeneral = totalGeneral.add(ing);
                    ventasTotal += cant;
                }
            }
        }
        sb.append("─".repeat(55)).append("\n");
        sb.append(String.format("%-15s %12d %20s%n", "TOTAL", ventasTotal,
                "$" + String.format("%,.2f", totalGeneral)));
        return sb.toString();
    }

    // --------------------------------------------------------------- PRODUCTOS MAS VENDIDOS

    public String generarReporteProductosMasVendidos(int limite) throws SQLException {
        String sql = "SELECT p.nombre, p.tipo, "
                   + "SUM(dv.cantidad) AS unidades_vendidas, "
                   + "SUM(dv.subtotal) AS total_generado "
                   + "FROM detalle_ventas dv "
                   + "JOIN productos p ON p.id_producto = dv.id_producto "
                   + "JOIN ventas v ON v.id_venta = dv.id_venta "
                   + "WHERE v.estado = 'COMPLETADA' "
                   + "GROUP BY p.id_producto, p.nombre, p.tipo "
                   + "ORDER BY unidades_vendidas DESC "
                   + "LIMIT ?";

        StringBuilder sb = new StringBuilder();
        sb.append("=== PRODUCTOS MAS VENDIDOS ===\n");
        sb.append("─".repeat(65)).append("\n");
        sb.append(String.format("%-5s %-30s %-12s %10s %15s%n",
                "#", "Producto", "Tipo", "Unidades", "Total Ventas"));
        sb.append("─".repeat(65)).append("\n");

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, limite);
            try (ResultSet rs = ps.executeQuery()) {
                int pos = 1;
                while (rs.next()) {
                    sb.append(String.format("%-5d %-30s %-12s %10d %15s%n",
                            pos++,
                            rs.getString("nombre"),
                            rs.getString("tipo"),
                            rs.getInt("unidades_vendidas"),
                            "$" + String.format("%,.2f", rs.getBigDecimal("total_generado"))));
                }
            }
        }
        return sb.toString();
    }

    // --------------------------------------------------------------- ESTADO INVENTARIO

    public String generarReporteInventario() throws SQLException {
        String sql = "SELECT p.nombre, p.tipo, i.cantidad_actual, i.cantidad_minima, "
                   + "CASE WHEN i.cantidad_actual = 0 THEN 'AGOTADO' "
                   + "     WHEN i.cantidad_actual <= i.cantidad_minima THEN 'BAJO STOCK' "
                   + "     ELSE 'DISPONIBLE' END AS estado "
                   + "FROM inventario i "
                   + "JOIN productos p ON p.id_producto = i.id_producto "
                   + "WHERE p.activo = 1 "
                   + "ORDER BY estado, p.nombre";

        StringBuilder sb = new StringBuilder();
        sb.append("=== ESTADO DEL INVENTARIO ===\n");
        sb.append("─".repeat(70)).append("\n");
        sb.append(String.format("%-30s %-12s %10s %10s %-12s%n",
                "Producto", "Tipo", "Stock Act.", "Stock Min.", "Estado"));
        sb.append("─".repeat(70)).append("\n");

        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sb.append(String.format("%-30s %-12s %10d %10d %-12s%n",
                        rs.getString("nombre"),
                        rs.getString("tipo"),
                        rs.getInt("cantidad_actual"),
                        rs.getInt("cantidad_minima"),
                        rs.getString("estado")));
            }
        }
        return sb.toString();
    }

    // --------------------------------------------------------------- COSTOS VS VENTAS

    public String generarReporteBalance(LocalDate desde, LocalDate hasta) throws SQLException {
        String sqlVentas = "SELECT COALESCE(SUM(total),0) FROM ventas "
                         + "WHERE DATE(fecha_venta) BETWEEN ? AND ? AND estado='COMPLETADA'";
        String sqlCostos = "SELECT COALESCE(SUM(monto),0) FROM costos "
                         + "WHERE fecha_costo BETWEEN ? AND ?";

        BigDecimal totalVentas = BigDecimal.ZERO;
        BigDecimal totalCostos = BigDecimal.ZERO;

        try (Connection con = ConexionBD.obtenerConexion()) {
            try (PreparedStatement ps = con.prepareStatement(sqlVentas)) {
                ps.setDate(1, Date.valueOf(desde));
                ps.setDate(2, Date.valueOf(hasta));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) totalVentas = rs.getBigDecimal(1);
                }
            }
            try (PreparedStatement ps = con.prepareStatement(sqlCostos)) {
                ps.setDate(1, Date.valueOf(desde));
                ps.setDate(2, Date.valueOf(hasta));
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) totalCostos = rs.getBigDecimal(1);
                }
            }
        }

        BigDecimal utilidad = totalVentas.subtract(totalCostos);
        StringBuilder sb = new StringBuilder();
        sb.append("=== BALANCE DE PERIODO ===\n");
        sb.append("Periodo: ").append(desde.format(FORMATO_FECHA))
          .append(" - ").append(hasta.format(FORMATO_FECHA)).append("\n");
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-20s %18s%n", "Total Ventas:", "$" + String.format("%,.2f", totalVentas)));
        sb.append(String.format("%-20s %18s%n", "Total Costos:", "$" + String.format("%,.2f", totalCostos)));
        sb.append("─".repeat(40)).append("\n");
        sb.append(String.format("%-20s %18s%n", "Utilidad Neta:",
                "$" + String.format("%,.2f", utilidad)));
        return sb.toString();
    }

    /** Devuelve un mapa tipo_costo -> total para graficos o listas en la vista. */
    public Map<String, BigDecimal> totalesPorTipoCosto() throws SQLException {
        Map<String, BigDecimal> resultado = new LinkedHashMap<>();
        String sql = "SELECT tipo_costo, SUM(monto) AS total FROM costos GROUP BY tipo_costo ORDER BY tipo_costo";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                resultado.put(rs.getString("tipo_costo"), rs.getBigDecimal("total"));
            }
        }
        return resultado;
    }
}
