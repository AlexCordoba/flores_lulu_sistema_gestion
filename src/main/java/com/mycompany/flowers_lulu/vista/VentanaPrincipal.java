package com.mycompany.flowers_lulu.vista;

import com.mycompany.flowers_lulu.servicio.InventarioServicio;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

/**
 * Ventana principal del sistema Flores Lulu.
 * Organiza los modulos en pestanas y muestra alertas de inventario al iniciar.
 */
public class VentanaPrincipal extends JFrame {

    private JLabel barraEstado;

    public VentanaPrincipal() {
        configurarVentana();
        construirUI();
        verificarAlertasInventario();
    }

    // ------------------------------------------------------------------ CONFIG

    private void configurarVentana() {
        setTitle("Flores Lulu - Sistema de Gestion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1024, 700);
        setMinimumSize(new Dimension(800, 550));
        setLocationRelativeTo(null);

        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}
    }

    // ------------------------------------------------------------------ UI

    private void construirUI() {
        setLayout(new BorderLayout());

        add(crearEncabezado(),    BorderLayout.NORTH);
        add(crearPestanas(),      BorderLayout.CENTER);
        add(crearBarraEstado(),   BorderLayout.SOUTH);
    }

    private JPanel crearEncabezado() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(230, 100, 130));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 16, 10, 16));

        JLabel titulo = new JLabel("Flores Lulu");
        titulo.setFont(new Font("SansSerif", Font.BOLD, 22));
        titulo.setForeground(Color.WHITE);
        JLabel subtitulo = new JLabel("Sistema de Gestion de Floristerria");
        subtitulo.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subtitulo.setForeground(new Color(255, 220, 230));

        JPanel panelTexto = new JPanel();
        panelTexto.setOpaque(false);
        panelTexto.setLayout(new BoxLayout(panelTexto, BoxLayout.Y_AXIS));
        panelTexto.add(titulo);
        panelTexto.add(subtitulo);
        panel.add(panelTexto, BorderLayout.WEST);
        return panel;
    }

    private JTabbedPane crearPestanas() {
        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setFont(new Font("SansSerif", Font.PLAIN, 13));

        tabs.addTab("Productos",   icono("P"), new PanelProductos(),  "Gestion de productos");
        tabs.addTab("Inventario",  icono("I"), new PanelInventario(), "Control de stock");
        tabs.addTab("Clientes",    icono("C"), new PanelClientes(),   "Gestion de clientes");
        tabs.addTab("Ventas",      icono("V"), new PanelVentas(),     "Registro de ventas");
        tabs.addTab("Costos",      icono("$"), new PanelCostos(),     "Registro de costos");
        tabs.addTab("Reportes",    icono("R"), new PanelReportes(),   "Informes y reportes");

        return tabs;
    }

    private JLabel crearBarraEstado() {
        barraEstado = new JLabel("  Sistema listo  |  Flores Lulu v1.0");
        barraEstado.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, Color.LIGHT_GRAY),
                BorderFactory.createEmptyBorder(3, 8, 3, 8)));
        barraEstado.setFont(new Font("SansSerif", Font.PLAIN, 11));
        return barraEstado;
    }

    // Icono de texto minimalista para las pestanas
    private Icon icono(String letra) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(new Color(200, 60, 90));
                g.setFont(new Font("SansSerif", Font.BOLD, 12));
                g.drawString(letra, x + 2, y + 12);
            }
            @Override public int getIconWidth()  { return 18; }
            @Override public int getIconHeight() { return 14; }
        };
    }

    // ------------------------------------------------------------------ ALERTAS

    private void verificarAlertasInventario() {
        SwingUtilities.invokeLater(() -> {
            try {
                InventarioServicio servicio = new InventarioServicio();
                var alertas = servicio.obtenerAlertas();
                if (!alertas.isEmpty()) {
                    StringBuilder msg = new StringBuilder(
                            "ALERTA: Los siguientes productos tienen stock bajo o agotado:\n\n");
                    alertas.forEach(inv ->
                        msg.append("  • ").append(inv.getNombreProducto())
                           .append(": ").append(inv.getCantidadActual())
                           .append(" unid. (min. ").append(inv.getCantidadMinima()).append(")\n")
                    );
                    JOptionPane.showMessageDialog(this, msg.toString(),
                            "Alerta de Inventario", JOptionPane.WARNING_MESSAGE);
                    barraEstado.setText("  ATENCION: " + alertas.size()
                            + " producto(s) con bajo stock  |  Flores Lulu v1.0");
                }
            } catch (SQLException ex) {
                barraEstado.setText("  Advertencia: no se pudo verificar inventario.");
            }
        });
    }
}
