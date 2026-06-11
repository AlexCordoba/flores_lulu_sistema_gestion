package com.mycompany.flowers_lulu.dao;

import com.mycompany.flowers_lulu.modelo.Inventario;
import com.mycompany.flowers_lulu.utilidad.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad Inventario.
 * Permite consultar y actualizar el stock de cada producto.
 */
public class InventarioDAO {

    // ------------------------------------------------------------------ LEER

    public List<Inventario> listarTodos() throws SQLException {
        List<Inventario> lista = new ArrayList<>();
        String sql = "SELECT i.*, p.nombre AS nombre_producto "
                   + "FROM inventario i "
                   + "JOIN productos p ON p.id_producto = i.id_producto "
                   + "WHERE p.activo = 1 "
                   + "ORDER BY p.nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Inventario> listarBajoStock() throws SQLException {
        List<Inventario> lista = new ArrayList<>();
        String sql = "SELECT i.*, p.nombre AS nombre_producto "
                   + "FROM inventario i "
                   + "JOIN productos p ON p.id_producto = i.id_producto "
                   + "WHERE i.cantidad_actual <= i.cantidad_minima AND p.activo = 1 "
                   + "ORDER BY i.cantidad_actual ASC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Inventario buscarPorProducto(int idProducto) throws SQLException {
        String sql = "SELECT i.*, p.nombre AS nombre_producto "
                   + "FROM inventario i "
                   + "JOIN productos p ON p.id_producto = i.id_producto "
                   + "WHERE i.id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    // --------------------------------------------------------------- INSERTAR

    public boolean insertar(Inventario inventario) throws SQLException {
        String sql = "INSERT INTO inventario (id_producto, cantidad_actual, cantidad_minima) VALUES (?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, inventario.getIdProducto());
            ps.setInt(2, inventario.getCantidadActual());
            ps.setInt(3, inventario.getCantidadMinima());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) inventario.setIdInventario(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // --------------------------------------------------------------- ACTUALIZAR

    public boolean actualizarStock(int idProducto, int nuevaCantidad) throws SQLException {
        String sql = "UPDATE inventario SET cantidad_actual = ? WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, nuevaCantidad);
            ps.setInt(2, idProducto);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean reducirStock(Connection con, int idProducto, int cantidad) throws SQLException {
        String sql = "UPDATE inventario SET cantidad_actual = cantidad_actual - ? "
                   + "WHERE id_producto = ? AND cantidad_actual >= ?";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cantidad);
            ps.setInt(2, idProducto);
            ps.setInt(3, cantidad);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean actualizarStockYMinimo(Inventario inventario) throws SQLException {
        String sql = "UPDATE inventario SET cantidad_actual=?, cantidad_minima=? WHERE id_producto=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, inventario.getCantidadActual());
            ps.setInt(2, inventario.getCantidadMinima());
            ps.setInt(3, inventario.getIdProducto());
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- MAPEO

    private Inventario mapear(ResultSet rs) throws SQLException {
        Inventario i = new Inventario();
        i.setIdInventario(rs.getInt("id_inventario"));
        i.setIdProducto(rs.getInt("id_producto"));
        i.setNombreProducto(rs.getString("nombre_producto"));
        i.setCantidadActual(rs.getInt("cantidad_actual"));
        i.setCantidadMinima(rs.getInt("cantidad_minima"));
        Timestamp ua = rs.getTimestamp("ultima_actualizacion");
        if (ua != null) i.setUltimaActualizacion(ua.toLocalDateTime());
        return i;
    }
}
