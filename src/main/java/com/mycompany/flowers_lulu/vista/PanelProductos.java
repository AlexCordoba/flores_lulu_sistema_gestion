package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.dao.InventarioDAO;
import com.mycompany.flowers_lulu.dao.ProductoDAO;
import com.mycompany.flowers_lulu.modelo.Inventario;
import com.mycompany.flowers_lulu.modelo.Producto;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

/**
 * Panel de gestion de productos.
 * Permite consultar, insertar, actualizar y eliminar productos.
 */
public class PanelProductos extends JPanel {

    private static final String[] COLUMNAS =
            {"ID", "Nombre", "Tipo", "Precio Compra", "Precio Venta", "Margen %", "Estado"};

    private static final String[] TIPOS_PRODUCTO =
            {"Flores", "Arreglos", "Accesorios", "Plantas", "Otros"};

    private final ProductoDAO  productoDAO  = new ProductoDAO();
    private final InventarioDAO inventarioDAO = new InventarioDAO();

    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JTextField        campoBusqueda;

    public PanelProductos() {
        inicializarComponentes();
        cargarDatos();
    }

    // ------------------------------------------------------------------ INIT UI

    private void inicializarComponentes() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelBusqueda(), BorderLayout.NORTH);
        add(crearPanelTabla(),    BorderLayout.CENTER);
        add(crearPanelBotones(),  BorderLayout.SOUTH);
    }

    private JPanel crearPanelBusqueda() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Buscar por nombre:"));
        campoBusqueda = new JTextField(22);
        campoBusqueda.addActionListener(e -> buscarProductos());
        panel.add(campoBusqueda);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarProductos());
        panel.add(btnBuscar);
        JButton btnTodos = new JButton("Ver todos");
        btnTodos.addActionListener(e -> { campoBusqueda.setText(""); cargarDatos(); });
        panel.add(btnTodos);
        return panel;
    }

    private JScrollPane crearPanelTabla() {
        modeloTabla = new DefaultTableModel(COLUMNAS, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(180);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(100);
        tabla.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(tabla);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnNuevo     = new JButton("Nuevo");
        JButton btnEditar    = new JButton("Editar");
        JButton btnEliminar  = new JButton("Eliminar");
        JButton btnActualizar = new JButton("Actualizar lista");

        btnNuevo.addActionListener(e -> mostrarDialogoProducto(null));
        btnEditar.addActionListener(e -> editarSeleccionado());
        btnEliminar.addActionListener(e -> eliminarSeleccionado());
        btnActualizar.addActionListener(e -> cargarDatos());

        panel.add(btnNuevo);
        panel.add(btnEditar);
        panel.add(btnEliminar);
        panel.add(btnActualizar);
        return panel;
    }

    // ------------------------------------------------------------------ DATOS

    private void cargarDatos() {
        try {
            poblarTabla(productoDAO.listarTodos());
        } catch (SQLException ex) {
            mostrarError("Error al cargar productos: " + ex.getMessage());
        }
    }

    private void buscarProductos() {
        String termino = campoBusqueda.getText().trim();
        if (termino.isEmpty()) { cargarDatos(); return; }
        try {
            poblarTabla(productoDAO.buscarPorNombre(termino));
        } catch (SQLException ex) {
            mostrarError("Error en la busqueda: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Producto> lista) {
        modeloTabla.setRowCount(0);
        for (Producto p : lista) {
            modeloTabla.addRow(new Object[]{
                    p.getIdProducto(),
                    p.getNombre(),
                    p.getTipo(),
                    String.format("$%,.2f", p.getPrecioCompra()),
                    String.format("$%,.2f", p.getPrecioVenta()),
                    p.calcularMargenUtilidad() + "%",
                    p.isActivo() ? "Activo" : "Inactivo"
            });
        }
    }

    // ------------------------------------------------------------------ CRUD ACTIONS

    private void editarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un producto para editar."); return; }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        try {
            Producto p = productoDAO.buscarPorId(id);
            if (p != null) mostrarDialogoProducto(p);
        } catch (SQLException ex) {
            mostrarError("Error al obtener producto: " + ex.getMessage());
        }
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un producto para eliminar."); return; }
        int id     = (int) modeloTabla.getValueAt(fila, 0);
        String nom = (String) modeloTabla.getValueAt(fila, 1);
        int resp = JOptionPane.showConfirmDialog(this,
                "Desactivar el producto \"" + nom + "\"?",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;
        try {
            if (productoDAO.eliminar(id)) {
                cargarDatos();
                JOptionPane.showMessageDialog(this, "Producto desactivado correctamente.");
            }
        } catch (SQLException ex) {
            mostrarError("Error al eliminar producto: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ DIALOGO FORMULARIO

    private void mostrarDialogoProducto(Producto productoExistente) {
        boolean esEdicion = productoExistente != null;
        JDialog dialogo = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                esEdicion ? "Editar Producto" : "Nuevo Producto",
                true);
        dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.setSize(420, 380);
        dialogo.setLocationRelativeTo(this);

        // --- Campos del formulario ---
        JTextField campoNombre  = new JTextField(20);
        JComboBox<String> cbTipo = new JComboBox<>(TIPOS_PRODUCTO);
        JTextArea areaDesc      = new JTextArea(3, 20);
        areaDesc.setLineWrap(true);
        JTextField campoPrecioC = new JTextField(12);
        JTextField campoPrecioV = new JTextField(12);
        JCheckBox chkActivo     = new JCheckBox("Activo", true);

        if (esEdicion) {
            campoNombre.setText(productoExistente.getNombre());
            cbTipo.setSelectedItem(productoExistente.getTipo());
            areaDesc.setText(productoExistente.getDescripcion());
            campoPrecioC.setText(productoExistente.getPrecioCompra().toPlainString());
            campoPrecioV.setText(productoExistente.getPrecioVenta().toPlainString());
            chkActivo.setSelected(productoExistente.isActivo());
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBorder(BorderFactory.createEmptyBorder(10, 14, 10, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        agregarCampoForm(form, gbc, 0, "Nombre: *",       campoNombre);
        agregarCampoForm(form, gbc, 1, "Tipo: *",         cbTipo);
        agregarCampoForm(form, gbc, 2, "Descripcion:",    new JScrollPane(areaDesc));
        agregarCampoForm(form, gbc, 3, "Precio Compra: *", campoPrecioC);
        agregarCampoForm(form, gbc, 4, "Precio Venta: *", campoPrecioV);
        agregarCampoForm(form, gbc, 5, "",                chkActivo);

        // --- Botones ---
        JButton btnGuardar   = new JButton("Guardar");
        JButton btnCancelar  = new JButton("Cancelar");
        JPanel panelBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtns.add(btnGuardar);
        panelBtns.add(btnCancelar);

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnGuardar.addActionListener(e -> {
            if (!validarCamposProducto(campoNombre, campoPrecioC, campoPrecioV)) return;
            try {
                Producto p = esEdicion ? productoExistente : new Producto();
                p.setNombre(campoNombre.getText().trim());
                p.setTipo((String) cbTipo.getSelectedItem());
                p.setDescripcion(areaDesc.getText().trim());
                p.setPrecioCompra(new BigDecimal(campoPrecioC.getText().trim().replace(",", ".")));
                p.setPrecioVenta(new BigDecimal(campoPrecioV.getText().trim().replace(",", ".")));
                p.setActivo(chkActivo.isSelected());

                boolean ok = esEdicion ? productoDAO.actualizar(p) : productoDAO.insertar(p);
                if (ok && !esEdicion) {
                    // Crear registro de inventario con stock 0
                    Inventario inv = new Inventario(p.getIdProducto(), p.getNombre(), 0, 5);
                    inventarioDAO.insertar(inv);
                }
                if (ok) {
                    cargarDatos();
                    dialogo.dispose();
                    JOptionPane.showMessageDialog(this,
                            "Producto " + (esEdicion ? "actualizado" : "registrado") + " correctamente.");
                }
            } catch (NumberFormatException ex) {
                mostrarError("Los precios deben ser numeros validos.");
            } catch (SQLException ex) {
                mostrarError("Error al guardar: " + ex.getMessage());
            }
        });

        dialogo.add(form, BorderLayout.CENTER);
        dialogo.add(panelBtns, BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    // ------------------------------------------------------------------ UTILIDADES

    private void agregarCampoForm(JPanel panel, GridBagConstraints gbc,
                                   int fila, String etiqueta, JComponent campo) {
        gbc.gridx = 0; gbc.gridy = fila; gbc.weightx = 0;
        panel.add(new JLabel(etiqueta), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(campo, gbc);
        gbc.fill = GridBagConstraints.NONE;
    }

    private boolean validarCamposProducto(JTextField nombre, JTextField pc, JTextField pv) {
        if (nombre.getText().trim().isEmpty()) {
            mostrarAviso("El nombre del producto es obligatorio."); return false;
        }
        try { new BigDecimal(pc.getText().trim().replace(",", ".")); }
        catch (NumberFormatException e) { mostrarAviso("Precio de compra invalido."); return false; }
        try { new BigDecimal(pv.getText().trim().replace(",", ".")); }
        catch (NumberFormatException e) { mostrarAviso("Precio de venta invalido."); return false; }
        return true;
    }

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
