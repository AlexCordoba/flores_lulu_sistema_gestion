package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.servicio.ReporteServicio;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Panel de reportes del negocio.
 * Genera informes de ventas, productos, inventario y balance.
 */
public class PanelReportes extends JPanel {

    private final ReporteServicio reporteServicio = new ReporteServicio();

    private JTextField campoDesde;
    private JTextField campoHasta;
    private JTextArea  areaResultado;

    public PanelReportes() {
        inicializarComponentes();
    }

    // ------------------------------------------------------------------ INIT UI

    private void inicializarComponentes() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(crearPanelControles(), BorderLayout.WEST);
        add(crearPanelResultado(), BorderLayout.CENTER);
    }

    private JPanel crearPanelControles() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createTitledBorder("Generar Reportes"));
        panel.setPreferredSize(new Dimension(220, 0));

        // Filtro de fechas
        JPanel panelFechas = new JPanel(new GridLayout(4, 1, 4, 4));
        panelFechas.setBorder(BorderFactory.createEmptyBorder(6, 6, 6, 6));
        panelFechas.add(new JLabel("Desde (yyyy-MM-dd):"));
        campoDesde = new JTextField(LocalDate.now().withDayOfMonth(1).toString());
        panelFechas.add(campoDesde);
        panelFechas.add(new JLabel("Hasta (yyyy-MM-dd):"));
        campoHasta = new JTextField(LocalDate.now().toString());
        panelFechas.add(campoHasta);
        panel.add(panelFechas);
        panel.add(Box.createVerticalStrut(10));

        // Botones de reportes
        String[] nombres = {
            "Ventas por periodo",
            "Productos mas vendidos",
            "Estado del inventario",
            "Balance (costos vs ventas)"
        };
        for (String nombre : nombres) {
            JButton btn = new JButton(nombre);
            btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, btn.getPreferredSize().height));
            btn.setAlignmentX(Component.CENTER_ALIGNMENT);
            final String n = nombre;
            btn.addActionListener(e -> generarReporte(n));
            panel.add(btn);
            panel.add(Box.createVerticalStrut(6));
        }

        JButton btnLimpiar = new JButton("Limpiar");
        btnLimpiar.setMaximumSize(new Dimension(Integer.MAX_VALUE, btnLimpiar.getPreferredSize().height));
        btnLimpiar.setAlignmentX(Component.CENTER_ALIGNMENT);
        btnLimpiar.addActionListener(e -> areaResultado.setText(""));
        panel.add(Box.createVerticalStrut(10));
        panel.add(btnLimpiar);

        return panel;
    }

    private JScrollPane crearPanelResultado() {
        areaResultado = new JTextArea();
        areaResultado.setEditable(false);
        areaResultado.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        areaResultado.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        areaResultado.setText("Seleccione un tipo de reporte para generarlo.\n");
        return new JScrollPane(areaResultado);
    }

    // ------------------------------------------------------------------ GENERACION

    private void generarReporte(String tipo) {
        LocalDate desde = parsearFecha(campoDesde.getText().trim(), "Desde");
        LocalDate hasta = parsearFecha(campoHasta.getText().trim(), "Hasta");
        if (desde == null || hasta == null) return;
        if (desde.isAfter(hasta)) {
            JOptionPane.showMessageDialog(this,
                    "La fecha 'Desde' no puede ser posterior a 'Hasta'.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return;
        }

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        try {
            String resultado = switch (tipo) {
                case "Ventas por periodo"           -> reporteServicio.generarReporteVentas(desde, hasta);
                case "Productos mas vendidos"        -> reporteServicio.generarReporteProductosMasVendidos(10);
                case "Estado del inventario"         -> reporteServicio.generarReporteInventario();
                case "Balance (costos vs ventas)"    -> reporteServicio.generarReporteBalance(desde, hasta);
                default -> "Tipo de reporte no reconocido.";
            };
            areaResultado.setText(resultado);
            areaResultado.setCaretPosition(0);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this,
                    "Error al generar reporte: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            setCursor(Cursor.getDefaultCursor());
        }
    }

    // ------------------------------------------------------------------ UTILIDADES

    private LocalDate parsearFecha(String texto, String campo) {
        try {
            return LocalDate.parse(texto);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this,
                    "Fecha '" + campo + "' invalida. Use formato yyyy-MM-dd.",
                    "Aviso", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }
}
