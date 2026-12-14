package com.example.tallerpintura.model;

/**
 * Trabajo de tipo Desabolladura (Taller de Pintura y Desabolladura).
 * <p>
 * Precio: $20.000 más $15.000 por cada abolladura; +$10.000 si el tamaño es Mediana
 * o +$25.000 si es Grande.
 */
public class Desabolladura extends Trabajo {

    public static final String TIPO = "Desabolladura";
    public static final String[] TAMANOS = {"Pequeña", "Mediana", "Grande"};
    private static final double PRECIO_BASE = 20000;
    private static final double PRECIO_POR_ABOLLADURA = 15000;
    private static final double RECARGO_MEDIANA = 10000;
    private static final double RECARGO_GRANDE = 25000;

    // atributos propios
    private int abolladuras;
    private String tamano;

    // constructor
    public Desabolladura(String patente, String marca, String modelo, int anio, Cliente cliente,
                         int abolladuras, String tamano) {
        super(patente, marca, modelo, anio, cliente);
        setAbolladuras(abolladuras);
        setTamano(tamano);
    }

    // Getters and setters
    public int getAbolladuras() {
        return abolladuras;
    }

    public void setAbolladuras(int abolladuras) {
        if (abolladuras < 1 || abolladuras > 15) {
            throw new IllegalArgumentException("La cantidad de abolladuras debe estar entre 1 y 15.");
        }
        this.abolladuras = abolladuras;
    }

    public String getTamano() {
        return tamano;
    }

    public void setTamano(String tamano) {
        validarOpcion(tamano, TAMANOS, "El tamaño debe ser Pequeña, Mediana o Grande.");
        this.tamano = tamano;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE + PRECIO_POR_ABOLLADURA * abolladuras;
        if (tamano.equals("Mediana")) {
            precio += RECARGO_MEDIANA;
        } else if (tamano.equals("Grande")) {
            precio += RECARGO_GRANDE;
        }
        return precio;
    }
}
