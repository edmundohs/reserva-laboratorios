package com.uni.reservalab.service;

import com.uni.reservalab.dao.DatosException;
import com.uni.reservalab.dao.UsuarioDAO;
import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.Usuario;

import java.util.List;
import java.util.regex.Pattern;

/** Administración de cuentas de usuario. La contraseña se guarda siempre cifrada con bcrypt. */
public class UsuarioService {

    public static final int LARGO_MINIMO_CLAVE = 8;
    /** Los estudiantes usan @uni.pe. */
    private static final Pattern CORREO_ESTUDIANTE = Pattern.compile("^[\\w.+-]+@uni\\.pe$");
    /** Los encargados y administradores usan @uni.edu.pe. */
    private static final Pattern CORREO_PERSONAL = Pattern.compile("^[\\w.+-]+@uni\\.edu\\.pe$");

    private final UsuarioDAO usuarioDAO;

    public UsuarioService(UsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public List<Usuario> listar() {
        return usuarioDAO.listar();
    }

    public void crear(String nombres, String apellidos, String correo, String clave, Rol rol) {
        String n = CatalogoService.texto(nombres, "Los nombres", 60);
        String a = CatalogoService.texto(apellidos, "Los apellidos", 60);
        String c = CatalogoService.texto(correo, "El correo", 100).toLowerCase();
        if (rol == null) {
            throw new NegocioException("Elige un rol.");
        }
        if (rol == Rol.ESTUDIANTE) {
            if (!CORREO_ESTUDIANTE.matcher(c).matches()) {
                throw new NegocioException("El correo de un estudiante debe terminar en @uni.pe (nombre@uni.pe).");
            }
        } else if (!CORREO_PERSONAL.matcher(c).matches()) {
            throw new NegocioException(
                    "El correo de un encargado o administrador debe terminar en @uni.edu.pe (nombre@uni.edu.pe).");
        }
        if (clave == null || clave.length() < LARGO_MINIMO_CLAVE) {
            throw new NegocioException("La contraseña debe tener al menos " + LARGO_MINIMO_CLAVE + " caracteres.");
        }
        try {
            usuarioDAO.insertar(n, a, c, PasswordHasher.hash(clave), rol);
        } catch (DatosException e) {
            throw CatalogoService.traducir(e, "Ya existe un usuario con el correo " + c + ".");
        }
    }

    public void setActivo(Usuario actor, int usuarioId, boolean activo) {
        if (!activo && actor.id() == usuarioId) {
            throw new NegocioException("No puedes desactivar tu propia cuenta.");
        }
        usuarioDAO.setActivo(usuarioId, activo);
    }

    public void desbloquear(int usuarioId) {
        usuarioDAO.desbloquear(usuarioId);
    }
}
