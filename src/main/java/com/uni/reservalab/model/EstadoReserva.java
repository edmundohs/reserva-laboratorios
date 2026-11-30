package com.uni.reservalab.model;

/** Estado de una reserva. Coincide con el CHECK de la columna Reserva.estado. */
public enum EstadoReserva {
    PENDIENTE("Pendiente"),
    APROBADA("Aprobada"),
    RECHAZADA("Rechazada"),
    CANCELADA("Cancelada");

    private final String valorBd;

    EstadoReserva(String valorBd) {
        this.valorBd = valorBd;
    }

    public String valorBd() {
        return valorBd;
    }

    public String etiqueta() {
        return valorBd;
    }

    public static EstadoReserva desdeBd(String valor) {
        for (EstadoReserva e : values()) {
            if (e.valorBd.equals(valor)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado desconocido: " + valor);
    }
}
