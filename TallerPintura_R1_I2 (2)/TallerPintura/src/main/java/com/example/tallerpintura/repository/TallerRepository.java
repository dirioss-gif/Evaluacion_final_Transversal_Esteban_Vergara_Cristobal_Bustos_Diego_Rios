package com.example.tallerpintura.repository;

import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.dao.ClienteDAO;
import com.example.tallerpintura.dao.TrabajoDAO;
import com.example.tallerpintura.model.Cliente;
import com.example.tallerpintura.model.Trabajo;

import java.util.List;

/**
 * Centraliza las operaciones del taller. Trabaja solo con las interfaces DAO
 * (la implementación concreta se le entrega al crearlo) y es lo único que usa el controlador.
 */
public class TallerRepository {

    private final TrabajoDAO trabajoDAO;
    private final ClienteDAO clienteDAO;

    public TallerRepository(TrabajoDAO trabajoDAO, ClienteDAO clienteDAO) {
        this.trabajoDAO = trabajoDAO;
        this.clienteDAO = clienteDAO;
    }

    public List<Trabajo> listarTrabajos() throws PersistenciaException {
        return trabajoDAO.obtenerTodos();
    }

    // devuelve el cliente con ese RUT, o null si aun no esta registrado
    private Cliente buscarCliente(String rut) throws PersistenciaException {
        for (Cliente cliente : clienteDAO.obtenerTodos()) {
            if (cliente.getRut().equalsIgnoreCase(rut.trim())) {
                return cliente;
            }
        }
        return null;
    }

    public void registrarTrabajo(Trabajo trabajo) throws PersistenciaException {
        // la patente no se puede repetir
        for (Trabajo existente : trabajoDAO.obtenerTodos()) {
            if (existente.getPatente().equals(trabajo.getPatente())) {
                throw new PersistenciaException("La patente " + trabajo.getPatente() + " ya está registrada.");
            }
        }
        asegurarCliente(trabajo.getCliente());
        trabajoDAO.insertar(trabajo);
    }

    public void modificarTrabajo(Trabajo trabajo) throws PersistenciaException {
        // R1: se compara con lo que hay guardado (el estado actual de la base de datos)
        Trabajo guardado = buscarTrabajo(trabajo.getPatente());
        if (guardado == null) {
            throw new PersistenciaException("El trabajo " + trabajo.getPatente() + " no está registrado.");
        }
        if (guardado.estaEntregado()) {
            throw new PersistenciaException("El trabajo " + guardado.getPatente()
                    + " ya fue Entregado y no puede editarse.");
        }
        validarTransicion(guardado.getIndiceEstado(), trabajo.getIndiceEstado());
        asegurarCliente(trabajo.getCliente());
        trabajoDAO.actualizar(trabajo);
    }

    public void eliminarTrabajo(String patente) throws PersistenciaException {
        // R1: un trabajo Entregado no se puede eliminar
        Trabajo guardado = buscarTrabajo(patente);
        if (guardado != null && guardado.estaEntregado()) {
            throw new PersistenciaException("El trabajo " + patente
                    + " ya fue Entregado y no puede eliminarse.");
        }
        trabajoDAO.eliminar(patente);
    }

    // R1: el estado solo puede mantenerse o avanzar exactamente al siguiente (sin retroceder ni saltar)
    private void validarTransicion(int indiceActual, int indiceNuevo) {
        if (indiceNuevo == indiceActual) {
            return; // se editan otros datos y el estado no cambia
        }
        if (indiceNuevo < indiceActual) {
            throw new IllegalArgumentException("No se puede retroceder el estado de "
                    + Trabajo.ESTADOS[indiceActual] + " a " + Trabajo.ESTADOS[indiceNuevo] + ".");
        }
        if (indiceNuevo > indiceActual + 1) {
            throw new IllegalArgumentException("No se puede saltar estados: desde "
                    + Trabajo.ESTADOS[indiceActual] + " solo se puede avanzar a "
                    + Trabajo.ESTADOS[indiceActual + 1] + ".");
        }
    }

    // devuelve el trabajo con esa patente, o null si no existe
    private Trabajo buscarTrabajo(String patente) throws PersistenciaException {
        for (Trabajo trabajo : trabajoDAO.obtenerTodos()) {
            if (trabajo.getPatente().equals(patente)) {
                return trabajo;
            }
        }
        return null;
    }

    // si el cliente no esta registrado, se registra en ese momento
    private void asegurarCliente(Cliente cliente) throws PersistenciaException {
        if (buscarCliente(cliente.getRut()) == null) {
            clienteDAO.insertar(cliente);
        }
    }
}
