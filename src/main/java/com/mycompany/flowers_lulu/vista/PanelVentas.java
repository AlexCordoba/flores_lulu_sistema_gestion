package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.dao.ClienteDAO;
import com.mycompany.flowers_lulu.dao.ProductoDAO;
import com.mycompany.flowers_lulu.dao.VentaDAO;
import com.mycompany.flowers_lulu.modelo.Cliente;
import com.mycompany.flowers_lulu.modelo.DetalleVenta;
import com.mycompany.flowers_lulu.modelo.Producto;
import com.mycompany.flowers_lulu.modelo.Venta;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Panel de gestion de ventas.
 * Permite registrar nuevas ventas (con detalle de productos),
 * consultar el historial, ver detalle y anular ventas.
 */
public class PanelVentas extends JPanel {

    private static final String[] COLUMNAS_VENTAS =
            {"ID", "Cliente", "Fecha", "Subtotal", "Descuento", "Total", "Metodo Pago", "Estado"};

    private static final String[] COLUMNAS_DETALLE =
            {"Producto", "Cantidad", "Precio Unit.", "Subtotal"};

    private static final String[] METODOS_PAGO =
            {"EFECTIVO", "TARJETA_CREDITO", "TARJETA_DEBITO", "TRANSFERENCIA", "NEQUI", "DAVIPLATA"};

    private final VentaDAO   ventaDAO   = new VentaDAO();
    private final ClienteDAO clienteDAO = new ClienteDAO();
    private final ProductoDAO productoDAO = new ProductoDAO();

    private JTable            tabla;
    private DefaultTableModel modeloTabla;
    private JTextField        campoDesde;
    private JTextField        campoHasta;

    public PanelVentas() {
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
        panel.add(new JLabel("Desde:"));
        campoDesde = new JTextField(LocalDate.now().withDayOfMonth(1).toString(), 11);
        panel.add(campoDesde);
        panel.add(new JLabel("Hasta:"));
        campoHasta = new JTextField(LocalDate.now().toString(), 11);
        panel.add(campoHasta);
        JButton btnFiltrar = new JButton("Filtrar");
        btnFiltrar.addActionListener(e -> filtrarPorPeriodo());
        panel.add(btnFiltrar);
        JButton btnTodas = new JButton("Ver todas");
        btnTodas.addActionListener(e -> cargarDatos());
        panel.add(btnTodas);
        return panel;
    }

    private JScrollPane crearPanelTabla() {
        modeloTabla = new DefaultTableModel(COLUMNAS_VENTAS, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
        tabla = new JTable(modeloTabla);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setRowHeight(22);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(40);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(150);
        tabla.getTableHeader().setReorderingAllowed(false);
        return new JScrollPane(tabla);
    }

    private JPanel crearPanelBotones() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        JButton btnNueva     = new JButton("Nueva Venta");
        JButton btnDetalle   = new JButton("Ver Detalle");
        JButton btnAnular    = new JButton("Anular Venta");
        JButton btnActualizar = new JButton("Actualizar lista");

        btnNueva.addActionListener(e -> mostrarDialogoNuevaVenta());
        btnDetalle.addActionListener(e -> verDetalleSeleccionado());
        btnAnular.addActionListener(e -> anularSeleccionado());
        btnActualizar.addActionListener(e -> cargarDatos());

        panel.add(btnNueva);
        panel.add(btnDetalle);
        panel.add(btnAnular);
        panel.add(btnActualizar);
        return panel;
    }

    // ------------------------------------------------------------------ DATOS

    private void cargarDatos() {
        try {
            poblarTabla(ventaDAO.listarTodas());
        } catch (SQLException ex) {
            mostrarError("Error al cargar ventas: " + ex.getMessage());
        }
    }

    private void filtrarPorPeriodo() {
        try {
            LocalDate desde = LocalDate.parse(campoDesde.getText().trim());
            LocalDate hasta = LocalDate.parse(campoHasta.getText().trim());
            poblarTabla(ventaDAO.listarPorPeriodo(Date.valueOf(desde), Date.valueOf(hasta)));
        } catch (DateTimeParseException ex) {
            mostrarAviso("Fechas invalidas. Use formato yyyy-MM-dd.");
        } catch (SQLException ex) {
            mostrarError("Error al filtrar ventas: " + ex.getMessage());
        }
    }

    private void poblarTabla(List<Venta> lista) {
        modeloTabla.setRowCount(0);
        for (Venta v : lista) {
            modeloTabla.addRow(new Object[]{
                    v.getIdVenta(),
                    v.getNombreCliente() != null ? v.getNombreCliente() : "Sin cliente",
                    v.getFechaVenta() != null ? v.getFechaVenta().toLocalDate().toString() : "-",
                    String.format("$%,.2f", v.getSubtotal()),
                    String.format("$%,.2f", v.getDescuento()),
                    String.format("$%,.2f", v.getTotal()),
                    v.getMetodoPago(),
                    v.getEstado()
            });
        }
    }

    // ------------------------------------------------------------------ CRUD ACTIONS

    private void verDetalleSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione una venta para ver su detalle."); return; }
        int idVenta = (int) modeloTabla.getValueAt(fila, 0);
        try {
            List<DetalleVenta> detalles = ventaDAO.listarDetalles(idVenta);
            mostrarDialogoDetalle(idVenta, detalles);
        } catch (SQLException ex) {
            mostrarError("Error al obtener detalle: " + ex.getMessage());
        }
    }

    private void anularSeleccionado() {
        int fila = tabla.getSelectedRow();
        if (fila < 0) { mostrarAviso("Seleccione una venta para anular."); return; }
        int    idVenta = (int) modeloTabla.getValueAt(fila, 0);
        String estado  = (String) modeloTabla.getValueAt(fila, 7);
        if ("ANULADA".equals(estado)) {
            mostrarAviso("Esta venta ya se encuentra anulada."); return;
        }
        int resp = JOptionPane.showConfirmDialog(this,
                "Anular la venta #" + idVenta + "?",
                "Confirmar anulacion", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;
        try {
            if (ventaDAO.eliminar(idVenta)) {
                cargarDatos();
                JOptionPane.showMessageDialog(this, "Venta anulada correctamente.");
            }
        } catch (SQLException ex) {
            mostrarError("Error al anular venta: " + ex.getMessage());
        }
    }

    // ------------------------------------------------------------------ DIALOGO NUEVA VENTA

    private void mostrarDialogoNuevaVenta() {
        JDialog dialogo = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Nueva Venta", true);
        dialogo.setLayout(new BorderLayout(8, 8));
        dialogo.setSize(680, 520);
        dialogo.setLocationRelativeTo(this);

        // --- Modelo de items del carrito ---
        DefaultTableModel modeloItems = new DefaultTableModel(
                new String[]{"ID Prod.", "Producto", "Cantidad", "Precio Unit.", "Subtotal"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        JTable tablaItems = new JTable(modeloItems);
        tablaItems.getColumnModel().getColumn(0).setPreferredWidth(50);
        tablaItems.getColumnModel().getColumn(1).setPreferredWidth(200);

        // --- Panel superior: cliente + producto ---
        JPanel panelSup = new JPanel(new GridBagLayout());
        panelSup.setBorder(BorderFactory.createEmptyBorder(8, 8, 4, 8));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        // Selector de cliente
        JComboBox<String> cbCliente;
        List<Cliente> clientes;
        try {
            clientes = clienteDAO.listarTodos();
        } catch (SQLException ex) {
            clientes = new java.util.ArrayList<>();
        }
        String[] nombresClientes = new String[clientes.size() + 1];
        nombresClientes[0] = "-- Sin cliente --";
        for (int i = 0; i < clientes.size(); i++) {
            nombresClientes[i + 1] = clientes.get(i).getNombreCompleto();
        }
        final List<Cliente> listaClientes = clientes;
        cbCliente = new JComboBox<>(nombresClientes);

        gbc.gridx = 0; gbc.gridy = 0; panelSup.add(new JLabel("Cliente:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelSup.add(cbCliente, gbc);

        // Selector de producto
        List<Producto> productos;
        try {
            productos = productoDAO.listarTodos();
        } catch (SQLException ex) {
            productos = new java.util.ArrayList<>();
        }
        final List<Producto> listaProductos = productos;
        JComboBox<String> cbProducto = new JComboBox<>();
        for (Producto p : productos) {
            cbProducto.addItem(p.getNombre() + " ($" + String.format("%,.2f", p.getPrecioVenta()) + ")");
        }

        JSpinner spinCantidad = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
        JLabel lblPrecioUnit  = new JLabel("$0.00");
        JButton btnAgregar    = new JButton("Agregar al carrito");

        // Actualizar precio unitario al cambiar producto
        cbProducto.addActionListener(e -> {
            int idx = cbProducto.getSelectedIndex();
            if (idx >= 0 && idx < listaProductos.size()) {
                lblPrecioUnit.setText("$" + String.format("%,.2f",
                        listaProductos.get(idx).getPrecioVenta()));
            }
        });
        if (!listaProductos.isEmpty()) {
            lblPrecioUnit.setText("$" + String.format("%,.2f",
                    listaProductos.get(0).getPrecioVenta()));
        }

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        panelSup.add(new JLabel("Producto:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelSup.add(cbProducto, gbc);

        JPanel panelCantPrecio = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        panelCantPrecio.add(new JLabel("Cantidad:"));
        panelCantPrecio.add(spinCantidad);
        panelCantPrecio.add(new JLabel("  Precio:"));
        panelCantPrecio.add(lblPrecioUnit);
        panelCantPrecio.add(btnAgregar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2; gbc.fill = GridBagConstraints.HORIZONTAL;
        panelSup.add(panelCantPrecio, gbc);

        // --- Panel central: tabla de items ---
        JScrollPane scrollItems = new JScrollPane(tablaItems);
        scrollItems.setPreferredSize(new Dimension(0, 160));

        JButton btnQuitar = new JButton("Quitar seleccionado");
        btnQuitar.addActionListener(e -> {
            int selFila = tablaItems.getSelectedRow();
            if (selFila >= 0) modeloItems.removeRow(selFila);
            actualizarTotalesDialogo(modeloItems, null, null, null);
        });

        // --- Panel inferior: totales + pago ---
        JTextField campoDescuento  = new JTextField("0", 8);
        JLabel lblSubtotal  = new JLabel("$0.00");
        JLabel lblTotal     = new JLabel("$0.00");
        JComboBox<String> cbMetodoPago = new JComboBox<>(METODOS_PAGO);

        // Listener para recalcular total al cambiar descuento
        campoDescuento.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    public void insertUpdate(javax.swing.event.DocumentEvent e)  { actualizarTotalesDialogo(modeloItems, lblSubtotal, lblTotal, campoDescuento); }
                    public void removeUpdate(javax.swing.event.DocumentEvent e)  { actualizarTotalesDialogo(modeloItems, lblSubtotal, lblTotal, campoDescuento); }
                    public void changedUpdate(javax.swing.event.DocumentEvent e) {}
                });

        JPanel panelTotales = new JPanel(new GridLayout(3, 2, 6, 4));
        panelTotales.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        panelTotales.add(new JLabel("Subtotal:"));   panelTotales.add(lblSubtotal);
        panelTotales.add(new JLabel("Descuento $:")); panelTotales.add(campoDescuento);
        panelTotales.add(new JLabel("TOTAL:"));      panelTotales.add(lblTotal);

        JPanel panelPago = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelPago.add(new JLabel("Metodo de pago:"));
        panelPago.add(cbMetodoPago);

        // Agregar producto al carrito
        btnAgregar.addActionListener(e -> {
            int idx = cbProducto.getSelectedIndex();
            if (idx < 0 || listaProductos.isEmpty()) return;
            Producto p = listaProductos.get(idx);
            int cantidad = (int) spinCantidad.getValue();
            BigDecimal precioU = p.getPrecioVenta();
            BigDecimal sub = precioU.multiply(new BigDecimal(cantidad));
            modeloItems.addRow(new Object[]{
                    p.getIdProducto(),
                    p.getNombre(),
                    cantidad,
                    String.format("$%,.2f", precioU),
                    String.format("$%,.2f", sub)
            });
            actualizarTotalesDialogo(modeloItems, lblSubtotal, lblTotal, campoDescuento);
        });

        // --- Botones dialogo ---
        JButton btnConfirmar = new JButton("Confirmar Venta");
        JButton btnCancelar  = new JButton("Cancelar");
        JPanel panelBtns = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtns.add(btnConfirmar);
        panelBtns.add(btnCancelar);

        btnCancelar.addActionListener(e -> dialogo.dispose());
        btnConfirmar.addActionListener(e -> {
            if (modeloItems.getRowCount() == 0) {
                mostrarAviso("Agregue al menos un producto a la venta."); return;
            }
            BigDecimal descuento;
            try { descuento = new BigDecimal(campoDescuento.getText().trim().replace(",", ".")); }
            catch (NumberFormatException ex) { mostrarAviso("Descuento invalido."); return; }

            Venta venta = new Venta();
            int idxCliente = cbCliente.getSelectedIndex();
            if (idxCliente > 0) {
                venta.setIdCliente(listaClientes.get(idxCliente - 1).getIdCliente());
            }
            venta.setDescuento(descuento);
            venta.setMetodoPago((String) cbMetodoPago.getSelectedItem());

            for (int r = 0; r < modeloItems.getRowCount(); r++) {
                int    idProd = (int)    modeloItems.getValueAt(r, 0);
                String nomProd = (String) modeloItems.getValueAt(r, 1);
                int    cant   = (int)    modeloItems.getValueAt(r, 2);
                String precStr = modeloItems.getValueAt(r, 3).toString()
                        .replace("$", "").replace(",", "");
                BigDecimal prec = new BigDecimal(precStr);
                venta.agregarDetalle(new DetalleVenta(idProd, nomProd, cant, prec));
            }
            venta.recalcularTotales();

            try {
                ventaDAO.registrar(venta);
                cargarDatos();
                dialogo.dispose();
                JOptionPane.showMessageDialog(this,
                        "Venta #" + venta.getIdVenta() + " registrada. Total: $"
                        + String.format("%,.2f", venta.getTotal()));
            } catch (SQLException ex) {
                mostrarError("Error al registrar venta: " + ex.getMessage());
            }
        });

        // --- Ensamblar dialogo ---
        JPanel panelCentro = new JPanel(new BorderLayout(4, 4));
        panelCentro.setBorder(BorderFactory.createEmptyBorder(0, 8, 0, 8));
        panelCentro.add(scrollItems, BorderLayout.CENTER);
        JPanel panelQuitar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        panelQuitar.add(btnQuitar);
        panelCentro.add(panelQuitar, BorderLayout.SOUTH);

        JPanel panelInf = new JPanel(new BorderLayout());
        panelInf.add(panelTotales, BorderLayout.NORTH);
        panelInf.add(panelPago,    BorderLayout.CENTER);
        panelInf.add(panelBtns,    BorderLayout.SOUTH);

        dialogo.add(panelSup,    BorderLayout.NORTH);
        dialogo.add(panelCentro, BorderLayout.CENTER);
        dialogo.add(panelInf,    BorderLayout.SOUTH);
        dialogo.setVisible(true);
    }

    private void actualizarTotalesDialogo(DefaultTableModel modelo,
                                           JLabel lblSubtotal, JLabel lblTotal,
                                           JTextField campoDescuento) {
        if (lblSubtotal == null) return;
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int r = 0; r < modelo.getRowCount(); r++) {
            String subStr = modelo.getValueAt(r, 4).toString()
                    .replace("$", "").replace(",", "");
            try { subtotal = subtotal.add(new BigDecimal(subStr)); }
            catch (NumberFormatException ignored) {}
        }
        BigDecimal descuento = BigDecimal.ZERO;
        if (campoDescuento != null) {
            try { descuento = new BigDecimal(campoDescuento.getText().trim().replace(",", ".")); }
            catch (NumberFormatException ignored) {}
        }
        BigDecimal total = subtotal.subtract(descuento);
        lblSubtotal.setText("$" + String.format("%,.2f", subtotal));
        lblTotal.setText("$" + String.format("%,.2f", total));
    }

    // ------------------------------------------------------------------ DIALOGO DETALLE

    private void mostrarDialogoDetalle(int idVenta, List<DetalleVenta> detalles) {
        JDialog dialogo = new JDialog(
                (Frame) SwingUtilities.getWindowAncestor(this),
                "Detalle de la venta #" + idVenta, true);
        dialogo.setLayout(new BorderLayout(6, 6));
        dialogo.setSize(500, 320);
        dialogo.setLocationRelativeTo(this);

        DefaultTableModel modelo = new DefaultTableModel(COLUMNAS_DETALLE, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        BigDecimal totalVenta = BigDecimal.ZERO;
        for (DetalleVenta d : detalles) {
            modelo.addRow(new Object[]{
                    d.getNombreProducto(),
                    d.getCantidad(),
                    String.format("$%,.2f", d.getPrecioUnitario()),
                    String.format("$%,.2f", d.getSubtotal())
            });
            totalVenta = totalVenta.add(d.getSubtotal());
        }
        JTable tablaDetalle = new JTable(modelo);
        tablaDetalle.getColumnModel().getColumn(0).setPreferredWidth(200);

        JLabel lblTotalDetalle = new JLabel("  Subtotal articulos: $" + String.format("%,.2f", totalVenta),
                SwingConstants.RIGHT);
        lblTotalDetalle.setBorder(BorderFactory.createEmptyBorder(4, 8, 4, 8));

        JButton btnCerrar = new JButton("Cerrar");
        btnCerrar.addActionListener(e -> dialogo.dispose());
        JPanel panelBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panelBtn.add(btnCerrar);

        dialogo.add(new JScrollPane(tablaDetalle), BorderLayout.CENTER);
        dialogo.add(lblTotalDetalle, BorderLayout.NORTH);
        dialogo.add(panelBtn, BorderLayout.SOUTH);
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
