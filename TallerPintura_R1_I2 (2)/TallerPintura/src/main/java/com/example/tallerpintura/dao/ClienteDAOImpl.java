package com.example.tallerpintura.dao;

import com.example.tallerpintura.bbdd.ConexionBD;
import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.model.Cliente;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAOImpl implements ClienteDAO {

    // metodo listar
    @Override
    public List<Cliente> obtenerTodos() throws PersistenciaException {

        List<Cliente> clientes = new ArrayList<>();
        String query = "SELECT * FROM cliente";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                clientes.add(new Cliente(
                        rs.getString("rut"),
                        rs.getString("nombre_completo"),
                        rs.getString("telefono")
                ));
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los clientes desde la base de datos.", e);
        }

        return clientes;
    }

    // metodo para insertar datos
    @Override
    public void insertar(Cliente cliente) throws PersistenciaException {

        String query = "INSERT INTO cliente (rut,nombre_completo,telefono) VALUES (?,?,?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, cliente.getRut());
            ps.setString(2, cliente.getNombreCompleto());
            ps.setString(3, cliente.getTelefono());

            ps.executeUpdate();
            System.out.println("Cliente insertado exitosamente");

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el cliente en la base de datos.", e);
        }
    }
}
