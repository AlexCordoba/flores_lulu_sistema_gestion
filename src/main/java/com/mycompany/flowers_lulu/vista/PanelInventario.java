package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.modelo.Inventario;
import com.mycompany.flowers_lulu.servicio.InventarioServicio;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel de gestion de inventario.
 * Muestra el stock de cada producto con resaltado visual para bajo stock.
 * Permite ajustar cantidades manualmente y consultar alertas.
 */
public class PanelInventario extends JPanel {

    private static final String[] COLUMNAS =
            {"ID Prod.", "Producto", "Stock Actual", "Stock Minimo", "Estado", "Ultima Actualizacion"};

    private static final Color COLOR_AGOTADO    = new Color(255, 180, 180);
    private static final Color COLOR_BAJO_STOCK = new Color(255, 230, 150);
    private static final Color COLOR_DISPONIBLE = new Color(200, 240, 200);

    private final InventarioServicio inventarioServicio = new InventarioServicio();

    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JCheckBox         chkSoloBajoStock;

    public PanelInventario() {
        inicializarComponentes();
        cargarDatos();
    }

    // ------------------------------------------------------------------ INIT UI

    private void inicializarComponentes() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelFiltros(),  BorderLayout.NORTH);
        add(crearPanelTabla(),    BorderLayout.CENTER);
        add(crearPanelBotones(),  BorderLayout.SOUTH);
    }

    private JPanel crearPanelFiltros() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        chkSoloBajoStock = new JCheckBox("Mostrar solo bajo stock / agotados");
        chkSoloBajoStock.addActionListener(e -> cargarDatos());
        panel.add(chkSoloBajoStock);
        JLabel leyenda = new JLabel("  Leyenda: ");
        panel.add(leyenda);
        panel.add(crearEtiquetaColor("Agotado",    COLOR_AGOTADO));
        panel.add(crearEtiquetaColor("Bajo Stock", COLOR_BAJO_STOCK));
        panel.add(crearEtiquetaColor("Disponible", COLOR_DISPONIBLE));
        return panel;
    }

    private JLabel crearEtiquetaColor(String texto, Color color) {
        JLabel lbl = new JLabel("  " + texto + "  ");
        lbl.setOpaque(true);
        lbl.setBackground(color);
        lbl.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        return lbl;
    }

    private JScrollPane crearPanelTabla() {
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(60);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabla.getTableHeader().setReorderingAllowed(false);

        // Renderizador para colorear filas segun estado
        DefaultTableCellRenderer renderizador = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value,
                    boolean isSelected, boolean hasFocus, int row, int col) {
                Component c = super.getTableCellRendererComponent(
                        t, value, isSelected, hasFocus, row, col);
                if (!isSelected) {
                    String estado = (String) modeloTabla.getValueAt(row, 4);
                    if ("AGOTADO".equals(estado))       c.setBackground(COLOR_AGOTADO);
                    else if ("BAJO STOCK".equals(estado)) c.setBackground(COLOR_BAJO_STOCK);
                    else                                  c.setBackground(COLOR_DISPONIBLE);
                }
                return c;
            }
        };
        for (int i = 0; i < COLUMNAS.length; i++) {
            tabla.getColumnModel().getColumn(i).setCellRenderer(renderizador);
        }

        return new JScrollPane(tabla);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnAjustar    = new JButton("Ajustar Stock");
        JButton btnActualizar = new JButton("Actualizar lista");

        btnAjustar.addActionListener(e -> ajustarStockSeleccionado());
        btnActualizar.addActionListener(e -> cargarDatos());

        panel.add(btnAjustar);
        panel.add(btnActualizar);
        return panel;
    }

    // ------------------------------------------------------------------ DATOS

    private void cargarDatos() {
        try {
            List<Inventario> lista = chkSoloBajoStock.isSelected()
                    ? inventarioServicio.obtenerAlertas()
                    : inventarioServicio.listarTodo();
            poblarTabla(lista);
        } catch (SQLException ex) {
            mostrarError("Error al cargar inventario: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Inventario> lista) {
        modeloTabla.setRowCount(0);
        for (Inventario inv : lista) {
            modeloTabla.addRow(new Object[]{
                    inv.getIdProducto(),
                    inv.getNombreProducto(),
                    inv.getCantidadActual(),
                    inv.getCantidadMinima(),
                    inv.getEstadoStock(),
                    inv.getUltimaActualizacion() != null
                            ? inv.getUltimaActualizacion().toLocalDate().toString()
                            : "-"
            });
        }
    }

    // ------------------------------------------------------------------ ACCIONES

    private void ajustarStockSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un producto para ajustar su stock."); return; }

        int idProducto  = (int) modeloTabla.getValueAt(fila, 0);
        String nombre   = (String) modeloTabla.getValueAt(fila, 1);
        int stockActual = (int) modeloTabla.getValueAt(fila, 2);
        int stockMinimo = (int) modeloTabla.getValueAt(fila, 3);

        JTextField campoActual  = new JTextField(String.valueOf(stockActual), 8);
        JTextField campoMinimo  = new JTextField(String.valueOf(stockMinimo), 8);

        JPanel form = new JPanel(new GridLayout(2, 2, 6, 6));
        form.add(new JLabel("Stock Actual:"));  form.add(campoActual);
        form.add(new JLabel("Stock Minimo:")); form.add(campoMinimo);

        int resp = JOptionPane.showConfirmDialog(this, form,
                "Ajustar stock de: " + nombre, JOptionPane.OK_CANCEL_OPTION);
        if (resp != JOptionPane.OK_OPTION) return;

        try {
            int nuevoActual  = Integer.parseInt(campoActual.getText().trim());
            int nuevoMinimo  = Integer.parseInt(campoMinimo.getText().trim());
            if (nuevoActual < 0 || nuevoMinimo < 0) {
                mostrarAviso("Los valores no pueden ser negativos."); return;
            }
            Inventario inv = new Inventario();
            inv.setIdProducto(idProducto);
            inv.setCantidadActual(nuevoActual);
            inv.setCantidadMinima(nuevoMinimo);
            if (inventarioServicio.ajustarInventario(inv)) {
                cargarDatos();
                JOptionPane.showMessageDialog(this, "Stock actualizado correctamente.");
            }
        } catch (NumberFormatException ex) {
            mostrarAviso("Ingrese valores numericos validos.");
        } catch (SQLException ex) {
            mostrarError("Error al actualizar stock: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ UTILIDADES

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
