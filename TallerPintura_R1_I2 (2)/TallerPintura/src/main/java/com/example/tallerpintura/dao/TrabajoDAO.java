package com.example.tallerpintura.dao;

import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.model.Trabajo;

import java.util.List;

/**
 * Operaciones de almacenamiento de trabajos (contrato).
 * <p>
 * Si una operación no puede completarse, debe lanzar PersistenciaException con un
 * mensaje que indique qué operación falló; la ventana muestra ese mensaje.
 */
public interface TrabajoDAO {

    /**
     * @return todos los trabajos almacenados, cada uno como objeto de su tipo
     *         (Auto, Motocicleta o Camión), con todos sus datos y su cliente.
     */
    List<Trabajo> obtenerTodos() throws PersistenciaException;

    /** Guarda un trabajo nuevo con todos sus datos, incluidos los propios de su tipo. */
    void insertar(Trabajo trabajo) throws PersistenciaException;

    /** Modifica todos los datos del trabajo que tiene la misma patente. */
    void actualizar(Trabajo trabajo) throws PersistenciaException;

    /** Elimina el trabajo con la patente indicada. */
    void eliminar(String patente) throws PersistenciaException;
}
