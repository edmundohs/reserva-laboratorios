package com.uni.reservalab.service;

import com.uni.reservalab.model.Reserva;

/** Avisa al estudiante el resultado de su solicitud (CU-08). */
public interface Notificador {

    void notificar(Reserva reserva, String mensaje);
}
