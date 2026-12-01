package com.uni.reservalab.service;

import com.uni.reservalab.dao.UsuarioDAO;
import com.uni.reservalab.model.CuentaUsuario;
import com.uni.reservalab.model.Usuario;

import java.util.Optional;

/** Inicio de sesión (RF-01) con bloqueo de la cuenta tras varios intentos fallidos. */
public class AuthService {

    public static final int MAXIMO_INTENTOS = 3;

    private final UsuarioDAO usuarioDAO;

    public AuthService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Usuario iniciarSesion(String correo, String clave) {
        if (correo == null || correo.isBlank() || clave == null || clave.isEmpty()) {
            throw new NegocioException("Ingresa tu correo y tu contraseña.");
        }
        Optional<CuentaUsuario> encontrada = usuarioDAO.buscarCuentaPorCorreo(correo.trim().toLowerCase());
        if (encontrada.isEmpty()) {
            throw new NegocioException("Correo o contraseña incorrectos.");
        }
        CuentaUsuario cuenta = encontrada.get();
        Usuario usuario = cuenta.usuario();

        if (!usuario.activo()) {
            throw new NegocioException("Tu cuenta está desactivada. Contacta al administrador.");
        }
        if (usuario.bloqueado()) {
            throw new NegocioException("Tu cuenta está bloqueada por intentos fallidos. Contacta al administrador.");
        }
        if (!PasswordHasher.verificar(clave, cuenta.passwordHash())) {
            usuarioDAO.registrarFallo(usuario.id(), MAXIMO_INTENTOS);
            int restantes = MAXIMO_INTENTOS - (cuenta.intentosFallidos() + 1);
            if (restantes <= 0) {
                throw new NegocioException("Contraseña incorrecta. Tu cuenta quedó bloqueada; contacta al administrador.");
            }
            throw new NegocioException("Correo o contraseña incorrectos. Intentos restantes: " + restantes + ".");
        }
        if (cuenta.intentosFallidos() > 0) {
            usuarioDAO.reiniciarFallos(usuario.id());
        }
        return usuario;
    }
}
