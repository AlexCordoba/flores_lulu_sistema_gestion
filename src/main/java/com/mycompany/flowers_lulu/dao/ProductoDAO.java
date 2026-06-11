package com.mycompany.flowers_lulu.dao;

import com.mycompany.flowers_lulu.modelo.Producto;
import com.mycompany.flowers_lulu.utilidad.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad Producto.
 * Implementa operaciones CRUD mediante JDBC y PreparedStatement.
 */
public class ProductoDAO {

    // ------------------------------------------------------------------ LEER

    public List<Producto> listarTodos() throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE activo = 1 ORDER BY nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public Producto buscarPorId(int idProducto) throws SQLException {
        String sql = "SELECT * FROM productos WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<Producto> buscarPorNombre(String nombre) throws SQLException {
        List<Producto> lista = new ArrayList<>();
        String sql = "SELECT * FROM productos WHERE nombre LIKE ? AND activo = 1 ORDER BY nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, "%" + nombre + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // --------------------------------------------------------------- INSERTAR

    public boolean insertar(Producto producto) throws SQLException {
        String sql = "INSERT INTO productos (nombre, tipo, descripcion, precio_compra, precio_venta, imagen_url, activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getTipo());
            ps.setString(3, producto.getDescripcion());
            ps.setBigDecimal(4, producto.getPrecioCompra());
            ps.setBigDecimal(5, producto.getPrecioVenta());
            ps.setString(6, producto.getImagenUrl());
            ps.setBoolean(7, producto.isActivo());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) producto.setIdProducto(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // --------------------------------------------------------------- ACTUALIZAR

    public boolean actualizar(Producto producto) throws SQLException {
        String sql = "UPDATE productos SET nombre=?, tipo=?, descripcion=?, "
                   + "precio_compra=?, precio_venta=?, imagen_url=?, activo=? "
                   + "WHERE id_producto=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, producto.getNombre());
            ps.setString(2, producto.getTipo());
            ps.setString(3, producto.getDescripcion());
            ps.setBigDecimal(4, producto.getPrecioCompra());
            ps.setBigDecimal(5, producto.getPrecioVenta());
            ps.setString(6, producto.getImagenUrl());
            ps.setBoolean(7, producto.isActivo());
            ps.setInt(8, producto.getIdProducto());
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- ELIMINAR

    /** Eliminacion logica: marca activo = FALSE en lugar de borrar el registro. */
    public boolean eliminar(int idProducto) throws SQLException {
        String sql = "UPDATE productos SET activo = 0 WHERE id_producto = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idProducto);
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- MAPEO

    private Producto mapear(ResultSet rs) throws SQLException {
        Producto p = new Producto();
        p.setIdProducto(rs.getInt("id_producto"));
        p.setNombre(rs.getString("nombre"));
        p.setTipo(rs.getString("tipo"));
        p.setDescripcion(rs.getString("descripcion"));
        p.setPrecioCompra(rs.getBigDecimal("precio_compra"));
        p.setPrecioVenta(rs.getBigDecimal("precio_venta"));
        p.setImagenUrl(rs.getString("imagen_url"));
        p.setActivo(rs.getBoolean("activo"));
        Timestamp ts = rs.getTimestamp("fecha_creacion");
        if (ts != null) p.setFechaCreacion(ts.toLocalDateTime());
        return p;
    }
}
