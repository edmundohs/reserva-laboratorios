package com.uni.reservalab.model;

/** Datos de autenticación de un usuario: el usuario, su hash bcrypt y sus intentos fallidos. */
public record CuentaUsuario(Usuario usuario, String passwordHash, int intentosFallidos) {
}
