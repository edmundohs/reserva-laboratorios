package com.uni.reservalab.model;

/** Usuario del sistema (estudiante, encargado o administrador). No incluye la contraseña. */
public record Usuario(int id, String nombres, String apellidos, String correo,
                      Rol rol, boolean activo, boolean bloqueado) {

    public String nombreCompleto() {
        return nombres + " " + apellidos;
    }

    @Override
    public String toString() {
        return nombreCompleto();
    }
}
