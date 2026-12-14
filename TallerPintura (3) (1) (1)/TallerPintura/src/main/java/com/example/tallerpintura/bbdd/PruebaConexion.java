package com.example.tallerpintura.bbdd;

import java.sql.Connection;
import java.sql.SQLException;

/** Ejecutar este main para verificar la conexión JDBC antes de crear el DAO. */
public class PruebaConexion {

    public static void main(String[] args) {
        try (Connection conexion = ConexionBD.obtenerConexion()) {
            System.out.println("Conexión exitosa a la base de datos tallerpintura.");

        } catch (SQLException e) {
            System.out.println("Error de Conexión: " + e.getMessage());
        }
    }
}
