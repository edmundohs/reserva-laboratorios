package com.uni.reservalab.service;

/** Se incumple una regla de negocio. El mensaje está pensado para mostrarse al usuario. */
public class NegocioException extends RuntimeException {

    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
