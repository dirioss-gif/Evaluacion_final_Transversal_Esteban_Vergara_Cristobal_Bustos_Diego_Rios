package com.example.tallerpintura.model;

/**
 * Trabajo de tipo Ambos: pintura y desabolladura juntas (Taller de Pintura y Desabolladura).
 * <p>
 * Precio: $60.000 más $28.000 por cada panel y $14.000 por cada abolladura.
 */
public class PinturaDesabolladura extends Trabajo {

    public static final String TIPO = "Ambos";
    private static final double PRECIO_BASE = 60000;
    private static final double PRECIO_POR_PANEL = 28000;
    private static final double PRECIO_POR_ABOLLADURA = 14000;

    // atributos propios
    private String color;
    private int paneles;
    private int abolladuras;

    // constructor
    public PinturaDesabolladura(String patente, String marca, String modelo, int anio, Cliente cliente,
                                String color, int paneles, int abolladuras) {
        super(patente, marca, modelo, anio, cliente);
        setColor(color);
        setPaneles(paneles);
        setAbolladuras(abolladuras);
    }

    // Getters and setters
    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = validarColor(color);
    }

    public int getPaneles() {
        return paneles;
    }

    public void setPaneles(int paneles) {
        if (paneles < 1 || paneles > 12) {
            throw new IllegalArgumentException("La cantidad de paneles debe estar entre 1 y 12.");
        }
        this.paneles = paneles;
    }

    public int getAbolladuras() {
        return abolladuras;
    }

    public void setAbolladuras(int abolladuras) {
        if (abolladuras < 1 || abolladuras > 15) {
            throw new IllegalArgumentException("La cantidad de abolladuras debe estar entre 1 y 15.");
        }
        this.abolladuras = abolladuras;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        return PRECIO_BASE + PRECIO_POR_PANEL * paneles + PRECIO_POR_ABOLLADURA * abolladuras;
    }
}
