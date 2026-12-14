package com.example.tallerpintura.dao;

import com.example.tallerpintura.bbdd.ConexionBD;
import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.model.Cliente;
import com.example.tallerpintura.model.Desabolladura;
import com.example.tallerpintura.model.Pintura;
import com.example.tallerpintura.model.PinturaDesabolladura;
import com.example.tallerpintura.model.Trabajo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

public class TrabajoDAOImpl implements TrabajoDAO {

    // ids del catalogo tipo_trabajo (vienen en el script de la base de datos)
    private static final int ID_TIPO_PINTURA = 1;
    private static final int ID_TIPO_DESABOLLADURA = 2;
    private static final int ID_TIPO_AMBOS = 3;

    // metodo listar
    @Override
    public List<Trabajo> obtenerTodos() throws PersistenciaException {

        List<Trabajo> trabajos = new ArrayList<>();
        // clientes ya creados: un cliente con varios trabajos es un solo objeto
        List<Cliente> clientes = new ArrayList<>();
        String query = "SELECT t.*, c.nombre_completo, c.telefono " +
                "FROM trabajo t INNER JOIN cliente c ON t.rut_cliente = c.rut";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                Cliente cliente = buscarOCrearCliente(clientes, rs);
                Trabajo trabajo;

                // segun el tipo se crea el trabajo de Pintura, Desabolladura o Ambos
                int idTipo = rs.getInt("id_tipo");
                if (idTipo == ID_TIPO_PINTURA) {
                    trabajo = new Pintura(
                            rs.getString("patente"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio"),
                            cliente,
                            rs.getString("color"),
                            rs.getInt("paneles"),
                            rs.getBoolean("garantia_extendida")
                    );
                } else if (idTipo == ID_TIPO_DESABOLLADURA) {
                    trabajo = new Desabolladura(
                            rs.getString("patente"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio"),
                            cliente,
                            rs.getInt("abolladuras"),
                            rs.getString("tamano")
                    );
                } else {
                    trabajo = new PinturaDesabolladura(
                            rs.getString("patente"),
                            rs.getString("marca"),
                            rs.getString("modelo"),
                            rs.getInt("anio"),
                            cliente,
                            rs.getString("color"),
                            rs.getInt("paneles"),
                            rs.getInt("abolladuras")
                    );
                }

                // el id_estado de la base de datos es la posicion en ESTADOS mas uno
                trabajo.setEstado(Trabajo.ESTADOS[rs.getInt("id_estado") - 1]);
                cliente.agregarTrabajo(trabajo);
                trabajos.add(trabajo);
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible listar los trabajos desde la base de datos.", e);
        }

        return trabajos;
    }

    // metodo para insertar datos
    @Override
    public void insertar(Trabajo trabajo) throws PersistenciaException {

        String query = "INSERT INTO trabajo " +
                "(patente,id_tipo,rut_cliente,id_estado,marca,modelo,anio," +
                "color,paneles,garantia_extendida,abolladuras,tamano) " +
                "VALUES (?,?,?,?,?,?,?,?,?,?,?,?)";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, trabajo.getPatente());
            ps.setInt(2, obtenerIdTipo(trabajo));
            ps.setString(3, trabajo.getCliente().getRut());
            ps.setInt(4, trabajo.getIndiceEstado() + 1);
            ps.setString(5, trabajo.getMarca());
            ps.setString(6, trabajo.getModelo());
            ps.setInt(7, trabajo.getAnio());
            asignarDatosPropios(ps, 8, trabajo);

            ps.executeUpdate();
            System.out.println("Trabajo insertado exitosamente");

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible guardar el trabajo en la base de datos.", e);
        }
    }

    // metodo para editar datos
    @Override
    public void actualizar(Trabajo trabajo) throws PersistenciaException {

        String query = "UPDATE trabajo SET rut_cliente=?, id_estado=?, marca=?, modelo=?, anio=?, " +
                "color=?, paneles=?, garantia_extendida=?, abolladuras=?, tamano=? " +
                "WHERE patente=?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, trabajo.getCliente().getRut());
            ps.setInt(2, trabajo.getIndiceEstado() + 1);
            ps.setString(3, trabajo.getMarca());
            ps.setString(4, trabajo.getModelo());
            ps.setInt(5, trabajo.getAnio());
            asignarDatosPropios(ps, 6, trabajo);
            ps.setString(11, trabajo.getPatente());

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No se encontro el trabajo a modificar.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible modificar el trabajo en la base de datos.", e);
        }
    }

    // metodo para eliminar datos
    @Override
    public void eliminar(String patente) throws PersistenciaException {

        String query = "DELETE FROM trabajo WHERE patente=?";

        try (Connection conexion = ConexionBD.obtenerConexion();
             PreparedStatement ps = conexion.prepareStatement(query)) {

            ps.setString(1, patente);

            int filas = ps.executeUpdate();

            if (filas == 0) {
                throw new PersistenciaException("No existe el trabajo con la patente indicada.");
            }

        } catch (SQLException e) {
            throw new PersistenciaException("No fue posible eliminar el trabajo de la base de datos.", e);
        }
    }

    // ------------------------------------------------------------ apoyo

    // devuelve el cliente de la fila actual: si ya fue creado lo reutiliza, si no lo crea
    private Cliente buscarOCrearCliente(List<Cliente> clientes, ResultSet rs) throws SQLException {
        String rut = rs.getString("rut_cliente");
        for (Cliente existente : clientes) {
            if (existente.getRut().equals(rut)) {
                return existente;
            }
        }
        Cliente nuevo = new Cliente(rut, rs.getString("nombre_completo"), rs.getString("telefono"));
        clientes.add(nuevo);
        return nuevo;
    }

    // devuelve el id del catalogo tipo_trabajo segun la clase del trabajo
    private int obtenerIdTipo(Trabajo trabajo) {
        if (trabajo instanceof Pintura) {
            return ID_TIPO_PINTURA;
        }
        if (trabajo instanceof Desabolladura) {
            return ID_TIPO_DESABOLLADURA;
        }
        return ID_TIPO_AMBOS;
    }

    // asigna las 5 columnas propias de cada tipo (color, paneles, garantia_extendida,
    // abolladuras y tamano) a partir de la posicion indicada.
    // Las que no corresponden al tipo se guardan como NULL.
    private void asignarDatosPropios(PreparedStatement ps, int posicion, Trabajo trabajo) throws SQLException {

        if (trabajo instanceof Pintura pintura) {
            ps.setString(posicion, pintura.getColor());
            ps.setInt(posicion + 1, pintura.getPaneles());
            ps.setBoolean(posicion + 2, pintura.isGarantiaExtendida());
            ps.setNull(posicion + 3, Types.INTEGER);
            ps.setNull(posicion + 4, Types.VARCHAR);

        } else if (trabajo instanceof Desabolladura desabolladura) {
            ps.setNull(posicion, Types.VARCHAR);
            ps.setNull(posicion + 1, Types.INTEGER);
            ps.setNull(posicion + 2, Types.BOOLEAN);
            ps.setInt(posicion + 3, desabolladura.getAbolladuras());
            ps.setString(posicion + 4, desabolladura.getTamano());

        } else if (trabajo instanceof PinturaDesabolladura ambos) {
            ps.setString(posicion, ambos.getColor());
            ps.setInt(posicion + 1, ambos.getPaneles());
            ps.setNull(posicion + 2, Types.BOOLEAN);
            ps.setInt(posicion + 3, ambos.getAbolladuras());
            ps.setNull(posicion + 4, Types.VARCHAR);
        }
    }
}
