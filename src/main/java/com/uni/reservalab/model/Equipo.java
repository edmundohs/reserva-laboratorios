package com.uni.reservalab.model;

/** Equipo que pertenece a un laboratorio. */
public record Equipo(int id, int laboratorioId, String codigo, String nombre, boolean activo) {
}
