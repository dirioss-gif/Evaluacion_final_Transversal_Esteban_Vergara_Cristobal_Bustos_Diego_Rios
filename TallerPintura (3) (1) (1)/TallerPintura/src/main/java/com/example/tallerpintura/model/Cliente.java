package com.example.tallerpintura.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Entidad relacionada (C4): cliente de uno o varios trabajos.
 * <p>
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo. El RUT no se modifica una vez creado.
 */
public class Cliente {

    // atributos
    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private List<Trabajo> trabajos = new ArrayList<>();

    // constructor
    public Cliente(String rut, String nombreCompleto, String telefono) {
        if (rut == null || !rut.trim().matches("\\d{7,8}-[0-9kK]")) {
            throw new IllegalArgumentException("El RUT debe tener el formato 12345678-9 (sin puntos y con guion).");
        }
        this.rut = rut.trim().toUpperCase();
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    // Getters and setters
    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        if (nombreCompleto == null || nombreCompleto.isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente no puede estar vacío.");
        }
        this.nombreCompleto = nombreCompleto.trim();
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        if (telefono == null || !telefono.trim().matches("\\d{9}")) {
            throw new IllegalArgumentException("El teléfono debe tener exactamente 9 dígitos.");
        }
        this.telefono = telefono.trim();
    }

    public List<Trabajo> getTrabajos() {
        return trabajos;
    }

    // colaboración: el cliente conoce a sus trabajos (relación de uno a muchos)
    public void agregarTrabajo(Trabajo trabajo) {
        trabajos.add(trabajo);
    }

    public int cantidadTrabajos() {
        return trabajos.size();
    }
}
