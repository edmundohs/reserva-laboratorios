package com.uni.reservalab.service;

import org.mindrot.jbcrypt.BCrypt;

/** Cifrado de contraseñas con bcrypt (RNF-02): nunca se guarda una contraseña en texto plano. */
public final class PasswordHasher {

    private static final int COSTO = 10;

    private PasswordHasher() {
    }

    public static String hash(String clave) {
        return BCrypt.hashpw(clave, BCrypt.gensalt(COSTO));
    }

    public static boolean verificar(String clave, String hash) {
        if (clave == null || hash == null) {
            return false;
        }
        try {
            return BCrypt.checkpw(clave, hash);
        } catch (RuntimeException e) {
            return false; // el hash guardado no tiene formato bcrypt
        }
    }
}
