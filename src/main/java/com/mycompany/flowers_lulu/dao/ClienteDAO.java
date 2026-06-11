package com.mycompany.flowers_lulu.dao;

import com.mycompany.flowers_lulu.modelo.Cliente;
import com.mycompany.flowers_lulu.utilidad.ConexionBD;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos para la entidad Cliente.
 * Implementa operaciones CRUD mediante JDBC y PreparedStatement.
 */
public class ClienteDAO {

    // ------------------------------------------------------------------ LEER

    public List<Cliente> listarTodos() throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE activo = 1 ORDER BY apellido, nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        }
        return lista;
    }

    public Cliente buscarPorId(int idCliente) throws SQLException {
        String sql = "SELECT * FROM clientes WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        }
        return null;
    }

    public List<Cliente> buscarPorNombre(String termino) throws SQLException {
        List<Cliente> lista = new ArrayList<>();
        String sql = "SELECT * FROM clientes WHERE (nombre LIKE ? OR apellido LIKE ?) "
                   + "AND activo = 1 ORDER BY apellido, nombre";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String patron = "%" + termino + "%";
            ps.setString(1, patron);
            ps.setString(2, patron);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) lista.add(mapear(rs));
            }
        }
        return lista;
    }

    // --------------------------------------------------------------- INSERTAR

    public boolean insertar(Cliente cliente) throws SQLException {
        String sql = "INSERT INTO clientes (nombre, apellido, telefono, email, direccion, fecha_cumpleanios, activo) "
                   + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getEmail());
            ps.setString(5, cliente.getDireccion());
            if (cliente.getFechaCumpleanios() != null)
                ps.setDate(6, Date.valueOf(cliente.getFechaCumpleanios()));
            else
                ps.setNull(6, Types.DATE);
            ps.setBoolean(7, cliente.isActivo());
            int filas = ps.executeUpdate();
            if (filas > 0) {
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) cliente.setIdCliente(keys.getInt(1));
                }
                return true;
            }
        }
        return false;
    }

    // --------------------------------------------------------------- ACTUALIZAR

    public boolean actualizar(Cliente cliente) throws SQLException {
        String sql = "UPDATE clientes SET nombre=?, apellido=?, telefono=?, email=?, "
                   + "direccion=?, fecha_cumpleanios=?, activo=? WHERE id_cliente=?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cliente.getNombre());
            ps.setString(2, cliente.getApellido());
            ps.setString(3, cliente.getTelefono());
            ps.setString(4, cliente.getEmail());
            ps.setString(5, cliente.getDireccion());
            if (cliente.getFechaCumpleanios() != null)
                ps.setDate(6, Date.valueOf(cliente.getFechaCumpleanios()));
            else
                ps.setNull(6, Types.DATE);
            ps.setBoolean(7, cliente.isActivo());
            ps.setInt(8, cliente.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- ELIMINAR

    public boolean eliminar(int idCliente) throws SQLException {
        String sql = "UPDATE clientes SET activo = 0 WHERE id_cliente = ?";
        try (Connection con = ConexionBD.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            return ps.executeUpdate() > 0;
        }
    }

    // --------------------------------------------------------------- MAPEO

    private Cliente mapear(ResultSet rs) throws SQLException {
        Cliente c = new Cliente();
        c.setIdCliente(rs.getInt("id_cliente"));
        c.setNombre(rs.getString("nombre"));
        c.setApellido(rs.getString("apellido"));
        c.setTelefono(rs.getString("telefono"));
        c.setEmail(rs.getString("email"));
        c.setDireccion(rs.getString("direccion"));
        Date fc = rs.getDate("fecha_cumpleanios");
        if (fc != null) c.setFechaCumpleanios(fc.toLocalDate());
        Timestamp fr = rs.getTimestamp("fecha_registro");
        if (fr != null) c.setFechaRegistro(fr.toLocalDateTime());
        c.setActivo(rs.getBoolean("activo"));
        return c;
    }
}
