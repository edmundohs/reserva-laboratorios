package com.uni.reservalab.model;

/** Rol de un usuario. Coincide con el CHECK de la columna Usuario.rol. */
public enum Rol {
    ESTUDIANTE("Estudiante"),
    ENCARGADO("Encargado"),
    ADMINISTRADOR("Administrador");

    private final String valorBd;

    Rol(String valorBd) {
        this.valorBd = valorBd;
    }

    public String valorBd() {
        return valorBd;
    }

    public String etiqueta() {
        return valorBd;
    }

    public static Rol desdeBd(String valor) {
        for (Rol r : values()) {
            if (r.valorBd.equals(valor)) {
                return r;
            }
        }
        throw new IllegalArgumentException("Rol desconocido: " + valor);
    }

    @Override
    public String toString() {
        return valorBd;
    }
}
