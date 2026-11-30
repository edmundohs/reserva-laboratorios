package com.uni.reservalab.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/** Reserva de un bloque horario de un laboratorio, con los datos que se muestran en pantalla. */
public record Reserva(int id, int estudianteId, String estudianteNombre,
                      int laboratorioId, String laboratorioCodigo, String laboratorioNombre,
                      LocalDate fecha, LocalTime horaInicio, LocalTime horaFin,
                      EstadoReserva estado, String motivoRechazo) {

    public LocalDateTime inicio() {
        return fecha.atTime(horaInicio);
    }

    public Reserva conEstado(EstadoReserva nuevoEstado, String motivo) {
        return new Reserva(id, estudianteId, estudianteNombre, laboratorioId, laboratorioCodigo,
                laboratorioNombre, fecha, horaInicio, horaFin, nuevoEstado, motivo);
    }
}
