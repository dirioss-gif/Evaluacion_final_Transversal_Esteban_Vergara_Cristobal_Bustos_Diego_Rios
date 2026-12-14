package com.example.tallerpintura.dao;

import com.example.tallerpintura.bbdd.PersistenciaException;
import com.example.tallerpintura.model.Cliente;

import java.util.List;

/** Operaciones de almacenamiento de clientes (contrato). */
public interface ClienteDAO {

    /** @return todos los clientes almacenados. */
    List<Cliente> obtenerTodos() throws PersistenciaException;

    /** Guarda un cliente nuevo. */
    void insertar(Cliente cliente) throws PersistenciaException;
}
