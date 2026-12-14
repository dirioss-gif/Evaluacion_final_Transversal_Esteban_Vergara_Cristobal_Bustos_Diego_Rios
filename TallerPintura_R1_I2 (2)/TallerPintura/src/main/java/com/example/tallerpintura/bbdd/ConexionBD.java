package com.example.tallerpintura.bbdd;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/** Centraliza los datos de conexión a la base de datos. Ninguna otra clase debe contenerlos. */
public final class ConexionBD {

    // Formato de URL MySQL / MariaDB (XAMPP) -> jdbc:mysql://<servidor>:<puerto>/<base_de_datos>
    private static final String URL = "jdbc:mysql://localhost:3306/tallerpintura";
    private static final String USUARIO = "root";
    private static final String CLAVE = "";

    private ConexionBD() {
        // Clase de utilidad: no necesita instancias.
    }

    /**
     * Entrega una conexión abierta a la base de datos.
     * Quien la utiliza debe cerrarla (se recomienda try-with-resources).
     *
     * @throws SQLException si no es posible conectarse.
     */
    public static Connection obtenerConexion() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    /** Cierra la conexión recibida (método de cierre del proyecto CRUD). */
    public static void cerrar(Connection conexion) throws PersistenciaException {
        try {
            conexion.close();
        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible cerrar la conexión.", e);
        }
    }
}
