package com.uni.reservalab.model;

/**
 * Modelo: un laboratorio reservable. Refleja la tabla Laboratorio de la base de datos.
 */
public record Laboratorio(int id, String codigo, String nombre, String ubicacion, int capacidad) {

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
