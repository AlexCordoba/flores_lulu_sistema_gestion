package com.mycompany.flowers_lulu.dao;

import com.mycompany.flowers_lulu.modelo.Costo;
import com.mycompany.flowers_lulu.utilidad.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad Costo.
 * Implementa operaciones CRUD mediante JDBC y PreparedStatement.
 */
public class CostoDAO {

    // ------------------------------------------------------------------ LEER

    public List<Costo> listarTodos() throws SQLException {
        List<Costo> lista = new ArrayList<>();
        String sql = "SELECT * FROM costos ORDER BY fecha_costo DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public List<Costo> listarPorTipo(String tipoCosto) throws SQLException {
        List<Costo> lista = new ArrayList<>();
        String sql = "SELECT * FROM costos WHERE tipo_costo = ? ORDER BY fecha_costo DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tipoCosto);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    public List<Costo> listarPorPeriodo(Date fechaInicio, Date fechaFin) throws SQLException {
        List<Costo> lista = new ArrayList<>();
        String sql = "SELECT * FROM costos WHERE fecha_costo BETWEEN ? AND ? ORDER BY fecha_costo DESC";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setDate(1, fechaInicio);
            ps.setDate(2, fechaFin);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // --------------------------------------------------------------- INSERTAR

    public boolean insertar(Costo costo) throws SQLException {
        String sql = "INSERT INTO costos (descripcion, tipo_costo, monto, fecha_costo, observaciones) "
                   + "VALUES (?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, costo.getDescripcion());
            ps.setString(2, costo.getTipoCosto());
            ps.setBigDecimal(3, costo.getMonto());
            ps.setDate(4, Date.valueOf(costo.getFechaCosto()));
            ps.setString(5, costo.getObservaciones());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) costo.setIdCosto(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // --------------------------------------------------------------- ACTUALIZAR

    public boolean actualizar(Costo costo) throws SQLException {
        String sql = "UPDATE costos SET descripcion=?, tipo_costo=?, monto=?, "
                   + "fecha_costo=?, observaciones=? WHERE id_costo=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, costo.getDescripcion());
            ps.setString(2, costo.getTipoCosto());
            ps.setBigDecimal(3, costo.getMonto());
            ps.setDate(4, Date.valueOf(costo.getFechaCosto()));
            ps.setString(5, costo.getObservaciones());
            ps.setInt(6, costo.getIdCosto());
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- ELIMINAR

    public boolean eliminar(int idCosto) throws SQLException {
        String sql = "DELETE FROM costos WHERE id_costo = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCosto);
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- MAPEO

    private Costo mapear(ResultSet rs) throws SQLException {
        Costo c = new Costo();
        c.setIdCosto(rs.getInt("id_costo"));
        c.setDescripcion(rs.getString("descripcion"));
        c.setTipoCosto(rs.getString("tipo_costo"));
        c.setMonto(rs.getBigDecimal("monto"));
        Date fc = rs.getDate("fecha_costo");
        if (fc != null) c.setFechaCosto(fc.toLocalDate());
        c.setObservaciones(rs.getString("observaciones"));
        Timestamp fr = rs.getTimestamp("fecha_registro");
        if (fr != null) c.setFechaRegistro(fr.toLocalDateTime());
        return c;
    }
}
