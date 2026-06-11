package com.mycompany.flowers_lulu.utilidad;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Utilidad de acceso a la base de datos MySQL mediante JDBC.
 * Cada llamada a obtenerConexion() abre una nueva conexion fisica.
 * Los metodos DAO son responsables de cerrarla usando try-with-resources.
 */
public class ConexionBD {

    private static final String URL =
            "jdbc:mysql://localhost:3306/flores_lulu"
            + "?useSSL=false"
            + "&serverTimezone=America/Bogota"
            + "&allowPublicKeyRetrieval=true"
            + "&characterEncoding=UTF-8";

    // Cambia estas credenciales segun tu instalacion de MySQL
    private static final String USUARIO   = "root";
    private static final String CONTRASENA = "";

    private ConexionBD() {}

    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CONTRASENA);
    }
}
