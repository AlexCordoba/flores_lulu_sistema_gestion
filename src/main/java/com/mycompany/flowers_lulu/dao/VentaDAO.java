package com.mycompany.flowers_lulu.dao;

import com.mycompany.flowers_lulu.modelo.DetalleVenta;
import com.mycompany.flowers_lulu.modelo.Venta;
import com.mycompany.flowers_lulu.utilidad.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para Venta y DetalleVenta.
 * El metodo registrar() usa transaccion para garantizar consistencia
 * entre ventas, detalle_ventas e inventario.
 */
public class VentaDAO {

    private final InventarioDAO inventarioDAO = new InventarioDAO();

    // ------------------------------------------------------------------ LEER

    public List<Venta> listarTodas() throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.*, CONCAT(c.nombre,' ',c.apellido) AS nombre_cliente "
                   + "FROM ventas v "
                   + "LEFT JOIN clientes c ON c.id_cliente = v.id_cliente "
                   + "ORDER BY v.fecha_venta DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapearVenta(rs));
        }
        return lista;
    }

    public List<Venta> listarPorPeriodo(Date fechaInicio, Date fechaFin) throws SQLException {
        List<Venta> lista = new ArrayList<>();
        String sql = "SELECT v.*, CONCAT(c.nombre,' ',c.apellido) AS nombre_cliente "
                   + "FROM ventas v "
                   + "LEFT JOIN clientes c ON c.id_cliente = v.id_cliente "
                   + "WHERE DATE(v.fecha_venta) BETWEEN ? AND ? "
                   + "ORDER BY v.fecha_venta DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, fechaInicio);
            ps.setDate(2, fechaFin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearVenta(rs));
            }
        }
        return lista;
    }

    public List<DetalleVenta> listarDetalles(int idVenta) throws SQLException {
        List<DetalleVenta> lista = new ArrayList<>();
        String sql = "SELECT dv.*, p.nombre AS nombre_producto "
                   + "FROM detalle_ventas dv "
                   + "JOIN productos p ON p.id_producto = dv.id_producto "
                   + "WHERE dv.id_venta = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapearDetalle(rs));
            }
        }
        return lista;
    }

    // --------------------------------------------------------------- REGISTRAR (transaccion)

    public boolean registrar(Venta venta) throws SQLException {
        Connection con = null;
        try {
            con = ConexionBD.obtenerConexion();
            con.setAutoCommit(false);

            // 1. Insertar encabezado de venta
            int idVenta = insertarEncabezado(con, venta);
            venta.setIdVenta(idVenta);

            // 2. Insertar cada linea de detalle y reducir stock
            for (DetalleVenta detalle : venta.getDetalles()) {
                detalle.setIdVenta(idVenta);
                insertarDetalle(con, detalle);
                boolean stockReducido = inventarioDAO.reducirStock(
                        con, detalle.getIdProducto(), detalle.getCantidad());
                if (!stockReducido) {
                    con.rollback();
                    throw new SQLException("Stock insuficiente para el producto: "
                            + detalle.getNombreProducto());
                }
            }

            con.commit();
            return true;
        } catch (SQLException e) {
            if (con != null) con.rollback();
            throw e;
        } finally {
            if (con != null) {
                con.setAutoCommit(true);
                con.close();
            }
        }
    }

    // --------------------------------------------------------------- ACTUALIZAR

    public boolean actualizarEstado(int idVenta, String nuevoEstado) throws SQLException {
        String sql = "UPDATE ventas SET estado = ? WHERE id_venta = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, nuevoEstado);
            ps.setInt(2, idVenta);
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- ELIMINAR

    public boolean eliminar(int idVenta) throws SQLException {
        String sql = "UPDATE ventas SET estado = 'ANULADA' WHERE id_venta = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idVenta);
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- HELPERS PRIVADOS

    private int insertarEncabezado(Connection con, Venta venta) throws SQLException {
        String sql = "INSERT INTO ventas (id_cliente, subtotal, descuento, total, metodo_pago, estado) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            if (venta.getIdCliente() > 0) ps.setInt(1, venta.getIdCliente());
            else                          ps.setNull(1, Types.INTEGER);
            ps.setBigDecimal(2, venta.getSubtotal());
            ps.setBigDecimal(3, venta.getDescuento());
            ps.setBigDecimal(4, venta.getTotal());
            ps.setString(5, venta.getMetodoPago());
            ps.setString(6, venta.getEstado());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        }
        throw new SQLException("No se pudo obtener el ID de la venta generada.");
    }

    private void insertarDetalle(Connection con, DetalleVenta detalle) throws SQLException {
        String sql = "INSERT INTO detalle_ventas (id_venta, id_producto, cantidad, precio_unitario, subtotal) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, detalle.getIdVenta());
            ps.setInt(2, detalle.getIdProducto());
            ps.setInt(3, detalle.getCantidad());
            ps.setBigDecimal(4, detalle.getPrecioUnitario());
            ps.setBigDecimal(5, detalle.getSubtotal());
            ps.executeUpdate();
        }
    }

    // --------------------------------------------------------------- MAPEO

    private Venta mapearVenta(ResultSet rs) throws SQLException {
        Venta v = new Venta();
        v.setIdVenta(rs.getInt("id_venta"));
        v.setIdCliente(rs.getInt("id_cliente"));
        v.setNombreCliente(rs.getString("nombre_cliente"));
        Timestamp fv = rs.getTimestamp("fecha_venta");
        if (fv != null) v.setFechaVenta(fv.toLocalDateTime());
        v.setSubtotal(rs.getBigDecimal("subtotal"));
        v.setDescuento(rs.getBigDecimal("descuento"));
        v.setTotal(rs.getBigDecimal("total"));
        v.setMetodoPago(rs.getString("metodo_pago"));
        v.setEstado(rs.getString("estado"));
        return v;
    }

    private DetalleVenta mapearDetalle(ResultSet rs) throws SQLException {
        DetalleVenta d = new DetalleVenta();
        d.setIdDetalle(rs.getInt("id_detalle"));
        d.setIdVenta(rs.getInt("id_venta"));
        d.setIdProducto(rs.getInt("id_producto"));
        d.setNombreProducto(rs.getString("nombre_producto"));
        d.setCantidad(rs.getInt("cantidad"));
        d.setPrecioUnitario(rs.getBigDecimal("precio_unitario"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        return d;
    }
}
