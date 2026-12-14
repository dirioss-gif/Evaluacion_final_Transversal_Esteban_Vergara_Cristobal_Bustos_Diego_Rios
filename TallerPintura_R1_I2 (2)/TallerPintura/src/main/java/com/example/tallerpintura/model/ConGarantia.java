package com.example.tallerpintura.model;

/**
 * Comportamiento de los trabajos que pueden contratarse con garantía extendida (contrato común, C3).
 */
public interface ConGarantia {

    boolean isGarantiaExtendida();

    void setGarantiaExtendida(boolean garantiaExtendida);
}
