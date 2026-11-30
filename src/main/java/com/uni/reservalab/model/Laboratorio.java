package com.uni.reservalab.model;

/** Laboratorio reservable. Refleja la tabla Laboratorio (con el nombre de su encargado). */
public record Laboratorio(int id, String codigo, String nombre, String ubicacion, int capacidad,
                          int encargadoId, String encargadoNombre, boolean activo) {

    @Override
    public String toString() {
        return codigo + " - " + nombre;
    }
}
