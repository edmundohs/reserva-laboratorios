package com.uni.reservalab.model;

/** Resumen de reservas de un laboratorio en un periodo (CU-06). */
public record UsoLaboratorio(String codigo, String nombre, int aprobadas, int pendientes,
                             int rechazadas, int canceladas, int total, double ocupacionPct) {

    public UsoLaboratorio conOcupacion(double pct) {
        return new UsoLaboratorio(codigo, nombre, aprobadas, pendientes, rechazadas, canceladas, total, pct);
    }
}
