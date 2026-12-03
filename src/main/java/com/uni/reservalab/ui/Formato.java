package com.uni.reservalab.ui;

import com.uni.reservalab.model.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/** Formatos de fecha y hora que se muestran en pantalla. */
public final class Formato {

    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm");

    private Formato() {
    }

    public static String fecha(LocalDate fecha) {
        return fecha == null ? "" : FECHA.format(fecha);
    }

    public static String hora(LocalTime hora) {
        return hora == null ? "" : HORA.format(hora);
    }

    public static String rango(LocalTime inicio, LocalTime fin) {
        return hora(inicio) + " - " + hora(fin);
    }

    public static String rango(Reserva r) {
        return rango(r.horaInicio(), r.horaFin());
    }

    public static String siNo(boolean valor) {
        return valor ? "Sí" : "No";
    }

    public static String porcentaje(double valor) {
        return String.format("%.1f %%", valor);
    }
}
