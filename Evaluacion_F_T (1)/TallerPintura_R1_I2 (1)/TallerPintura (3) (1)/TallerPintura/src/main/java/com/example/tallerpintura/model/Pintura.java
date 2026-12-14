package com.example.tallerpintura.model;

/**
 * Trabajo de tipo Pintura (Taller de Pintura y Desabolladura).
 * <p>
 * Precio: $40.000 más $30.000 por cada panel; +10% si se contrata garantía extendida.
 */
public class Pintura extends Trabajo implements ConGarantia {

    public static final String TIPO = "Pintura";
    private static final double PRECIO_BASE = 40000;
    private static final double PRECIO_POR_PANEL = 30000;
    private static final double RECARGO_GARANTIA = 0.10;

    // atributos propios
    private String color;
    private int paneles;
    private boolean garantiaExtendida;

    // constructor
    public Pintura(String patente, String marca, String modelo, int anio, Cliente cliente,
                   String color, int paneles, boolean garantiaExtendida) {
        super(patente, marca, modelo, anio, cliente);
        setColor(color);
        setPaneles(paneles);
        this.garantiaExtendida = garantiaExtendida;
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

    @Override
    public boolean isGarantiaExtendida() {
        return garantiaExtendida;
    }

    @Override
    public void setGarantiaExtendida(boolean garantiaExtendida) {
        this.garantiaExtendida = garantiaExtendida;
    }

    @Override
    public String getTipo() {
        return TIPO;
    }

    @Override
    public double calcularPrecio() {
        double precio = PRECIO_BASE + PRECIO_POR_PANEL * paneles;
        if (garantiaExtendida) {
            precio += precio * RECARGO_GARANTIA;
        }
        return precio;
    }
}
