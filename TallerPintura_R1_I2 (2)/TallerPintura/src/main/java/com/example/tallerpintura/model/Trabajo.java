package com.example.tallerpintura.model;

import java.time.Year;

/**
 * Datos comunes de todos los trabajos del Taller de Pintura y Desabolladura.
 * <p>
 * La patente del auto es el identificador: se define al crear el trabajo y no se modifica.
 * Los métodos set rechazan los datos inválidos con una IllegalArgumentException
 * cuyo mensaje explica el motivo.
 */
public abstract class Trabajo {

    // lista cerrada de estados, en el orden definido (el primero es el de registro)
    public static final String[] ESTADOS = {"Ingresado", "En proceso", "Listo", "Entregado"};
    public static final int ANIO_MINIMO = 1980;

    // atributos
    private final String patente;
    private String marca;
    private String modelo;
    private int anio;
    private String estado;
    private Cliente cliente;

    // constructor
    protected Trabajo(String patente, String marca, String modelo, int anio, Cliente cliente) {
        if (patente == null || patente.isBlank()) {
            throw new IllegalArgumentException("La patente no puede estar vacía.");
        }
        String patenteLimpia = patente.trim().toUpperCase();
        if (!patenteLimpia.matches("[A-Z]{4}\\d{2}|[A-Z]{2}\\d{4}")) {
            throw new IllegalArgumentException("La patente debe tener el formato BCDF12 o AB1234.");
        }
        this.patente = patenteLimpia;
        setMarca(marca);
        setModelo(modelo);
        setAnio(anio);
        setCliente(cliente);
        this.estado = ESTADOS[0];
    }

    // Getters and setters

    /** @return patente del auto (no se puede modificar). */
    public String getPatente() {
        return patente;
    }

    public String getMarca() {
        return marca;
    }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new IllegalArgumentException("La marca no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public String getModelo() {
        return modelo;
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new IllegalArgumentException("El modelo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public int getAnio() {
        return anio;
    }

    public void setAnio(int anio) {
        int anioActual = Year.now().getValue();
        if (anio < ANIO_MINIMO || anio > anioActual) {
            throw new IllegalArgumentException("El año debe estar entre " + ANIO_MINIMO + " y " + anioActual + ".");
        }
        this.anio = anio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        for (String valido : ESTADOS) {
            if (valido.equals(estado)) {
                this.estado = estado;
                return;
            }
        }
        throw new IllegalArgumentException("El estado debe ser Ingresado, En proceso, Listo o Entregado.");
    }

    /** @return posición del estado en la lista ESTADOS (0 es el primero). */
    public int getIndiceEstado() {
        for (int i = 0; i < ESTADOS.length; i++) {
            if (ESTADOS[i].equals(estado)) {
                return i;
            }
        }
        return 0;
    }

    /** @return true si el trabajo ya llegó al último estado (Entregado): no se edita ni se elimina. */
    public boolean estaEntregado() {
        return getIndiceEstado() == ESTADOS.length - 1;
    }

    /** @return el estado que sigue al actual, o null si ya está Entregado. */
    public String getEstadoSiguiente() {
        int siguiente = getIndiceEstado() + 1;
        return siguiente < ESTADOS.length ? ESTADOS[siguiente] : null;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        if (cliente == null) {
            throw new IllegalArgumentException("El trabajo debe tener un cliente.");
        }
        this.cliente = cliente;
    }

    // ------------------------------------------------------------ apoyo para las clases hijas

    /** Rechaza el valor si no pertenece a la lista cerrada de opciones. */
    protected void validarOpcion(String valor, String[] opciones, String mensaje) {
        for (String opcion : opciones) {
            if (opcion.equals(valor)) {
                return;
            }
        }
        throw new IllegalArgumentException(mensaje);
    }

    /** Rechaza el color si está vacío (lo usan Pintura y Ambos). */
    protected String validarColor(String color) {
        if (color == null || color.isBlank()) {
            throw new IllegalArgumentException("El color no puede estar vacío.");
        }
        return color.trim();
    }

    /** @return tipo: "Pintura", "Desabolladura" o "Ambos". */
    public abstract String getTipo();

    /** @return precio del trabajo, en pesos. */
    public abstract double calcularPrecio();
}
