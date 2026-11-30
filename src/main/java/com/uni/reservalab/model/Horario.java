package com.uni.reservalab.model;

import java.time.LocalTime;

/** Bloque horario de una hora con su estado para un estudiante. */
public record Horario(LocalTime inicio, LocalTime fin, EstadoHorario estado) {
}
