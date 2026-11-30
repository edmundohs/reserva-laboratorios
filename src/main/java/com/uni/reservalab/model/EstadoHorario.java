package com.uni.reservalab.model;

/** Situación de un bloque horario de un laboratorio, vista por un estudiante. */
public enum EstadoHorario {
    LIBRE("Libre", "fila-libre"),
    OCUPADO("Ocupado", "fila-ocupado"),
    MI_SOLICITUD("Tu solicitud pendiente", "fila-pendiente"),
    MI_RESERVA("Tu reserva aprobada", "fila-propia"),
    PASADO("No disponible", "fila-pasado");

    private final String etiqueta;
    private final String claseCss;

    EstadoHorario(String etiqueta, String claseCss) {
        this.etiqueta = etiqueta;
        this.claseCss = claseCss;
    }

    public String etiqueta() {
        return etiqueta;
    }

    public String claseCss() {
        return claseCss;
    }
}
