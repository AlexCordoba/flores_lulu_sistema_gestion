package com.mycompany.flowers_lulu.servicio;

import com.mycompany.flowers_lulu.dao.InventarioDAO;
import com.mycompany.flowers_lulu.modelo.Inventario;

import java.sql.SQLException;
import java.util.List;

/**
 * Logica de negocio para gestion de inventario.
 * Centraliza validaciones de stock y generacion de alertas.
 */
public class InventarioServicio {

    private final InventarioDAO inventarioDAO = new InventarioDAO();

    /** Devuelve todos los items cuyo stock es igual o menor al minimo configurado. */
    public List<Inventario> obtenerAlertas() throws SQLException {
        return inventarioDAO.listarBajoStock();
    }

    /**
     * Verifica si existe suficiente stock para satisfacer una cantidad solicitada.
     *
     * @return true si hay stock suficiente
     */
    public boolean verificarDisponibilidad(int idProducto, int cantidadSolicitada) throws SQLException {
        Inventario inv = inventarioDAO.buscarPorProducto(idProducto);
        return inv != null && inv.getCantidadActual() >= cantidadSolicitada;
    }

    /** Aumenta el stock de un producto (ingreso de mercancia). */
    public boolean ingresarMercancia(int idProducto, int cantidad) throws SQLException {
        Inventario inv = inventarioDAO.buscarPorProducto(idProducto);
        if (inv == null) return false;
        int nueva = inv.getCantidadActual() + cantidad;
        return inventarioDAO.actualizarStock(idProducto, nueva);
    }

    /** Permite ajustar manualmente cantidad y stock minimo. */
    public boolean ajustarInventario(Inventario inventario) throws SQLException {
        return inventarioDAO.actualizarStockYMinimo(inventario);
    }

    public List<Inventario> listarTodo() throws SQLException {
        return inventarioDAO.listarTodos();
    }
}
