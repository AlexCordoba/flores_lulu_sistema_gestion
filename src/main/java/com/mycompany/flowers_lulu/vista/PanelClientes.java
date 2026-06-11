package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.dao.ClienteDAO;
import com.mycompany.flowers_lulu.modelo.Cliente;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Panel de gestion de clientes.
 * Permite consultar, insertar, actualizar y eliminar clientes.
 */
public class PanelClientes extends JPanel {

    private static final String[] COLUMNAS =
            {"ID", "Nombre", "Apellido", "Telefono", "Email", "Direccion", "F. Registro"};

    private final ClienteDAO clienteDAO = new ClienteDAO();

    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JTextField        campoBusqueda;

    public PanelClientes() {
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
        panel.add(new JLabel("Buscar por nombre/apellido:"));
        campoBusqueda = new JTextField(20);
        campoBusqueda.addActionListener(e -> buscarClientes());
        panel.add(campoBusqueda);
        JButton btnBuscar = new JButton("Buscar");
        btnBuscar.addActionListener(e -> buscarClientes());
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
        tabla.getColumnModel().getColumn(1).setPreferredWidth(130);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(130);
        tabla.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(tabla);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnNuevo      = new JButton("Nuevo");
        JButton btnEditar     = new JButton("Editar");
        JButton btnEliminar   = new JButton("Eliminar");
        JButton btnActualizar = new JButton("Actualizar lista");

        btnNuevo.addActionListener(e -> mostrarDialogoCliente(null));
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
            poblarTabla(clienteDAO.listarTodos());
        } catch (SQLException ex) {
            mostrarError("Error al cargar clientes: " + ex.getMessage());
        }
    }

    private void buscarClientes() {
        String termino = campoBusqueda.getText().trim();
        if (termino.isEmpty()) { cargarDatos(); return; }
        try {
            poblarTabla(clienteDAO.buscarPorNombre(termino));
        } catch (SQLException ex) {
            mostrarError("Error en la busqueda: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Cliente> lista) {
        modeloTabla.setRowCount(0);
        for (Cliente c : lista) {
            modeloTabla.addRow(new Object[]{
                    c.getIdCliente(),
                    c.getNombre(),
                    c.getApellido(),
                    c.getTelefono(),
                    c.getEmail(),
                    c.getDireccion(),
                    c.getFechaRegistro() != null ? c.getFechaRegistro().toLocalDate() : "-"
            });
        }
    }

    // ------------------------------------------------------------------ CRUD ACTIONS

    private void editarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un cliente para editar."); return; }
        int id = (int) modeloTabla.getValueAt(fila, 0);
        try {
            Cliente c = clienteDAO.buscarPorId(id);
            if (c != null) mostrarDialogoCliente(c);
        } catch (SQLException ex) {
            mostrarError("Error al obtener cliente: " + ex.getMessage());
        }
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un cliente para eliminar."); return; }
        int    id  = (int) modeloTabla.getValueAt(fila, 0);
        String nom = modeloTabla.getValueAt(fila, 1) + " " + modeloTabla.getValueAt(fila, 2);
        int resp = JOptionPane.showConfirmDialog(this,
                "Desactivar al cliente \"" + nom + "\"?",
                "Confirmar", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;
        try {
            if (clienteDAO.eliminar(id)) {
                cargarDatos();
                JOptionPane.showMessageDialog(this, "Cliente desactivado correctamente.");
            }
        } catch (SQLException ex) {
            mostrarError("Error al eliminar cliente: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ DIALOGO FORMULARIO

    private void mostrarDialogoCliente(Cliente clienteExistente) {
        boolean esEdicion = clienteExistente != null;
        JDialog dialogo = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                esEdicion ? "Editar Cliente" : "Nuevo Cliente", true);
        dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.setSize(420, 340);
        dialogo.setLocationRelativeTo(this);

        JTextField campoNombre    = new JTextField(20);
        JTextField campoApellido  = new JTextField(20);
        JTextField campoTelefono  = new JTextField(15);
        JTextField campoEmail     = new JTextField(20);
        JTextField campoDireccion = new JTextField(20);
        JTextField campoCumple    = new JTextField(10);

        if (esEdicion) {
            campoNombre.setText(clienteExistente.getNombre());
            campoApellido.setText(clienteExistente.getApellido());
            campoTelefono.setText(clienteExistente.getTelefono());
            campoEmail.setText(clienteExistente.getEmail());
            campoDireccion.setText(clienteExistente.getDireccion());
            if (clienteExistente.getFechaCumpleanios() != null)
                campoCumple.setText(clienteExistente.getFechaCumpleanios().toString());
        }

        JPanel form = new JPanel(new GridLayout(6, 2, 6, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        form.add(new JLabel("Nombre: *"));        form.add(campoNombre);
        form.add(new JLabel("Apellido: *"));       form.add(campoApellido);
        form.add(new JLabel("Telefono:"));         form.add(campoTelefono);
        form.add(new JLabel("Email:"));            form.add(campoEmail);
        form.add(new JLabel("Direccion:"));        form.add(campoDireccion);
        form.add(new JLabel("Cumpleanos (yyyy-MM-dd):")); form.add(campoCumple);

        JButton btnGuardar  = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel panelBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtns.add(btnGuardar);
        panelBtns.add(btnCancelar);

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnGuardar.addActionListener(e -> {
            if (campoNombre.getText().trim().isEmpty() || campoApellido.getText().trim().isEmpty()) {
                mostrarAviso("Nombre y apellido son obligatorios."); return;
            }
            Cliente c = esEdicion ? clienteExistente : new Cliente();
            c.setNombre(campoNombre.getText().trim());
            c.setApellido(campoApellido.getText().trim());
            c.setTelefono(campoTelefono.getText().trim());
            c.setEmail(campoEmail.getText().trim());
            c.setDireccion(campoDireccion.getText().trim());
            String cumple = campoCumple.getText().trim();
            if (!cumple.isEmpty()) {
                try { c.setFechaCumpleanios(LocalDate.parse(cumple)); }
                catch (DateTimeParseException ex) {
                    mostrarAviso("Formato de fecha invalido. Use yyyy-MM-dd."); return;
                }
            }
            c.setActivo(true);
            try {
                boolean ok = esEdicion ? clienteDAO.actualizar(c) : clienteDAO.insertar(c);
                if (ok) {
                    cargarDatos();
                    dialogo.dispose();
                    JOptionPane.showMessageDialog(this,
                            "Cliente " + (esEdicion ? "actualizado" : "registrado") + " correctamente.");
                }
            } catch (SQLException ex) {
                mostrarError("Error al guardar cliente: " + ex.getMessage());
            }
        });

        dialogo.add(form, BorderLayout.CENTER);
        dialogo.add(panelBtns, BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    // ------------------------------------------------------------------ UTILIDADES

    private void mostrarError(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    private void mostrarAviso(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Aviso", JOptionPane.WARNING_MESSAGE);
    }
}
