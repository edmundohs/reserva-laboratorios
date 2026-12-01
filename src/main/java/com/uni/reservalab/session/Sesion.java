package com.uni.reservalab.session;

import com.uni.reservalab.model.Usuario;

/** Usuario que inició sesión en la aplicación. */
public final class Sesion {

    private static Usuario actual;

    private Sesion() {
    }

    public static void iniciar(Usuario usuario) {
        actual = usuario;
    }

    public static Usuario usuario() {
        if (actual == null) {
            throw new IllegalStateException("No hay una sesión iniciada.");
        }
        return actual;
    }

    public static void cerrar() {
        actual = null;
    }
}
