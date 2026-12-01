package com.uni.reservalab.service;

import com.uni.reservalab.model.Reserva;

import java.util.logging.Logger;

/**
 * Notificador del prototipo: registra el aviso en el log de la aplicación.
 * Para enviar correos reales basta con otra implementación de Notificador (por ejemplo, SMTP).
 * El estudiante además ve el resultado y el motivo en la pestaña «Mis reservas».
 */
public class NotificadorLog implements Notificador {

    private static final Logger LOG = Logger.getLogger(NotificadorLog.class.getName());

    @Override
    public void notificar(Reserva reserva, String mensaje) {
        LOG.info("Notificación para " + reserva.estudianteNombre() + ": " + mensaje);
    }
}
