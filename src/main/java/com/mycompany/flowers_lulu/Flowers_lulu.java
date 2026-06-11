package com.mycompany.flowers_lulu;

import com.mycompany.flowers_lulu.utilidad.ConexionBD;
import com.mycompany.flowers_lulu.vista.VentanaPrincipal;

import javax.swing.*;
import java.sql.Connection;
import java.sql.SQLException;

/**
 * Punto de entrada del sistema de gestion Flores Lulu.
 *
 * Pasos antes de ejecutar:
 *   1. Ejecutar src/main/resources/schema.sql en MySQL para crear la base de datos.
 *   2. Verificar credenciales en ConexionBD (usuario / contrasena).
 *   3. Compilar con Maven: mvn clean package
 *   4. Ejecutar: mvn exec:java  o  java -jar target/flowers_lulu-1.0-SNAPSHOT.jar
 */
public class Flowers_lulu {

    public static void main(String[] args) {
        if (!verificarConexion()) return;

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }

    private static boolean verificarConexion() {
        try (Connection con = ConexionBD.obtenerConexion()) {
            System.out.println("Conexion a la base de datos establecida correctamente.");
            return true;
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                    "No se pudo conectar a la base de datos.\n\n"
                    + "Verifique:\n"
                    + "  1. Que MySQL este ejecutandose en el puerto 3306.\n"
                    + "  2. Que la base de datos 'flores_lulu' exista (ejecute schema.sql).\n"
                    + "  3. Las credenciales en ConexionBD.java.\n\n"
                    + "Detalle: " + e.getMessage(),
                    "Error de conexion", JOptionPane.ERROR_MESSAGE);
            return false;
        }
    }
}
