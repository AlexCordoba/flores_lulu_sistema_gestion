package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.dao.CostoDAO;
import com.mycompany.flowers_lulu.modelo.Costo;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Panel de gestion de costos.
 * Permite registrar, consultar, editar y eliminar los costos del negocio.
 */
public class PanelCostos extends JPanel {

    private static final String[] COLUMNAS =
            {"ID", "Descripcion", "Tipo", "Monto", "Fecha", "Observaciones"};

    private static final String[] TIPOS_COSTO =
            {"Proveedores", "Servicios", "Transporte", "Personal", "Arrendamiento", "Otros"};

    private final CostoDAO costoDAO = new CostoDAO();

    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JComboBox<String> cbFiltroTipo;

    public PanelCostos() {
        inicializarComponentes();
        cargarDatos();
    }

    // ------------------------------------------------------------------ INIT UI

    private void inicializarComponentes() {
        setLayout(new BorderLayout(5, 5));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelFiltro(),   BorderLayout.NORTH);
        add(crearPanelTabla(),    BorderLayout.CENTER);
        add(crearPanelBotones(),  BorderLayout.SOUTH);
    }

    private JPanel crearPanelFiltro() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panel.add(new JLabel("Filtrar por tipo:"));
        String[] opciones = new String[TIPOS_COSTO.length + 1];
        opciones[0] = "Todos";
        System.arraycopy(TIPOS_COSTO, 0, opciones, 1, TIPOS_COSTO.length);
        cbFiltroTipo = new JComboBox<>(opciones);
        cbFiltroTipo.addActionListener(e -> cargarDatos());
        panel.add(cbFiltroTipo);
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
        tabla.getColumnModel().getColumn(1).setPreferredWidth(200);
        tabla.getColumnModel().getColumn(5).setPreferredWidth(180);
        tabla.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(tabla);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnNuevo      = new JButton("Nuevo");
        JButton btnEditar     = new JButton("Editar");
        JButton btnEliminar   = new JButton("Eliminar");
        JButton btnActualizar = new JButton("Actualizar lista");

        btnNuevo.addActionListener(e -> mostrarDialogoCosto(null));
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
            String tipoSeleccionado = (String) cbFiltroTipo.getSelectedItem();
            List<Costo> lista = "Todos".equals(tipoSeleccionado)
                    ? costoDAO.listarTodos()
                    : costoDAO.listarPorTipo(tipoSeleccionado);
            poblarTabla(lista);
        } catch (SQLException ex) {
            mostrarError("Error al cargar costos: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Costo> lista) {
        modeloTabla.setRowCount(0);
        for (Costo c : lista) {
            modeloTabla.addRow(new Object[]{
                    c.getIdCosto(),
                    c.getDescripcion(),
                    c.getTipoCosto(),
                    String.format("$%,.2f", c.getMonto()),
                    c.getFechaCosto() != null ? c.getFechaCosto().toString() : "-",
                    c.getObservaciones()
            });
        }
    }

    // ------------------------------------------------------------------ CRUD ACTIONS

    private void editarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un costo para editar."); return; }
        // Reconstruir objeto Costo desde la fila para edicion
        Costo c = new Costo();
        c.setIdCosto((int) modeloTabla.getValueAt(fila, 0));
        c.setDescripcion((String) modeloTabla.getValueAt(fila, 1));
        c.setTipoCosto((String) modeloTabla.getValueAt(fila, 2));
        String montoStr = modeloTabla.getValueAt(fila, 3).toString().replace("$", "").replace(",", "");
        c.setMonto(new BigDecimal(montoStr));
        String fechaStr = (String) modeloTabla.getValueAt(fila, 4);
        if (!"-".equals(fechaStr)) c.setFechaCosto(LocalDate.parse(fechaStr));
        Object obs = modeloTabla.getValueAt(fila, 5);
        c.setObservaciones(obs != null ? obs.toString() : "");
        mostrarDialogoCosto(c);
    }

    private void eliminarSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione un costo para eliminar."); return; }
        int    id  = (int) modeloTabla.getValueAt(fila, 0);
        String desc = (String) modeloTabla.getValueAt(fila, 1);
        int resp = JOptionPane.showConfirmDialog(this,
                "Eliminar el costo \"" + desc + "\"? Esta accion no se puede deshacer.",
                "Confirmar eliminacion", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;
        try {
            if (costoDAO.eliminar(id)) {
                cargarDatos();
                JOptionPane.showMessageDialog(this, "Costo eliminado correctamente.");
            }
        } catch (SQLException ex) {
            mostrarError("Error al eliminar costo: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ DIALOGO FORMULARIO

    private void mostrarDialogoCosto(Costo costoExistente) {
        boolean esEdicion = costoExistente != null;
        JDialog dialogo = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                esEdicion ? "Editar Costo" : "Nuevo Costo", true);
        dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.setSize(420, 320);
        dialogo.setLocationRelativeTo(this);

        JTextField campoDesc   = new JTextField(22);
        JComboBox<String> cbTipo = new JComboBox<>(TIPOS_COSTO);
        JTextField campoMonto  = new JTextField(12);
        JTextField campoFecha  = new JTextField(LocalDate.now().toString(), 12);
        JTextArea  areaObs     = new JTextArea(3, 22);
        areaObs.setLineWrap(true);

        if (esEdicion) {
            campoDesc.setText(costoExistente.getDescripcion());
            cbTipo.setSelectedItem(costoExistente.getTipoCosto());
            campoMonto.setText(costoExistente.getMonto().toPlainString());
            if (costoExistente.getFechaCosto() != null)
                campoFecha.setText(costoExistente.getFechaCosto().toString());
            if (costoExistente.getObservaciones() != null)
                areaObs.setText(costoExistente.getObservaciones());
        }

        JPanel form = new JPanel(new GridLayout(5, 2, 6, 8));
        form.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        form.add(new JLabel("Descripcion: *"));   form.add(campoDesc);
        form.add(new JLabel("Tipo: *"));           form.add(cbTipo);
        form.add(new JLabel("Monto ($): *"));      form.add(campoMonto);
        form.add(new JLabel("Fecha (yyyy-MM-dd):")); form.add(campoFecha);
        form.add(new JLabel("Observaciones:"));    form.add(new JScrollPane(areaObs));

        JButton btnGuardar  = new JButton("Guardar");
        JButton btnCancelar = new JButton("Cancelar");
        JPanel panelBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtns.add(btnGuardar);
        panelBtns.add(btnCancelar);

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnGuardar.addActionListener(e -> {
            if (campoDesc.getText().trim().isEmpty()) {
                mostrarAviso("La descripcion es obligatoria."); return;
            }
            BigDecimal monto;
            try { monto = new BigDecimal(campoMonto.getText().trim().replace(",", ".")); }
            catch (NumberFormatException ex) { mostrarAviso("Monto invalido."); return; }
            LocalDate fecha;
            try { fecha = LocalDate.parse(campoFecha.getText().trim()); }
            catch (DateTimeParseException ex) { mostrarAviso("Fecha invalida. Use yyyy-MM-dd."); return; }

            Costo c = esEdicion ? costoExistente : new Costo();
            c.setDescripcion(campoDesc.getText().trim());
            c.setTipoCosto((String) cbTipo.getSelectedItem());
            c.setMonto(monto);
            c.setFechaCosto(fecha);
            c.setObservaciones(areaObs.getText().trim());
            try {
                boolean ok = esEdicion ? costoDAO.actualizar(c) : costoDAO.insertar(c);
                if (ok) {
                    cargarDatos();
                    dialogo.dispose();
                    JOptionPane.showMessageDialog(this,
                            "Costo " + (esEdicion ? "actualizado" : "registrado") + " correctamente.");
                }
            } catch (SQLException ex) {
                mostrarError("Error al guardar costo: " + ex.getMessage());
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
