package com.uni.reservalab.service;

import com.uni.reservalab.dao.DatosException;
import com.uni.reservalab.dao.EquipoDAO;
import com.uni.reservalab.dao.LaboratorioDAO;
import com.uni.reservalab.dao.UsuarioDAO;
import com.uni.reservalab.model.Equipo;
import com.uni.reservalab.model.Laboratorio;
import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.Usuario;

import java.util.List;

/** Gestión de laboratorios y equipos por el administrador (CU-05). */
public class CatalogoService {

    private final LaboratorioDAO laboratorioDAO;
    private final EquipoDAO equipoDAO;
    private final UsuarioDAO usuarioDAO;

    public CatalogoService(LaboratorioDAO laboratorioDAO, EquipoDAO equipoDAO, UsuarioDAO usuarioDAO) {
        this.laboratorioDAO = laboratorioDAO;
        this.equipoDAO = equipoDAO;
        this.usuarioDAO = usuarioDAO;
    }

    // ---- laboratorios ----

    public List<Laboratorio> laboratorios() {
        return laboratorioDAO.listar(false);
    }

    public List<Laboratorio> laboratoriosActivos() {
        return laboratorioDAO.listar(true);
    }

    public List<Usuario> encargadosDisponibles() {
        return usuarioDAO.listarActivosPorRol(Rol.ENCARGADO);
    }

    public void crearLaboratorio(String codigo, String nombre, String ubicacion, String capacidad, Usuario encargado) {
        Datos d = validarLaboratorio(codigo, nombre, ubicacion, capacidad, encargado);
        try {
            laboratorioDAO.insertar(d.codigo, d.nombre, d.ubicacion, d.capacidad, encargado.id());
        } catch (DatosException e) {
            throw traducir(e, "Ya existe un laboratorio con el código " + d.codigo + ".");
        }
    }

    public void actualizarLaboratorio(int id, String codigo, String nombre, String ubicacion,
                                      String capacidad, Usuario encargado) {
        Datos d = validarLaboratorio(codigo, nombre, ubicacion, capacidad, encargado);
        try {
            laboratorioDAO.actualizar(id, d.codigo, d.nombre, d.ubicacion, d.capacidad, encargado.id());
        } catch (DatosException e) {
            throw traducir(e, "Ya existe un laboratorio con el código " + d.codigo + ".");
        }
    }

    public void setLaboratorioActivo(int id, boolean activo) {
        laboratorioDAO.setActivo(id, activo);
    }

    // ---- equipos ----

    public List<Equipo> equipos(int laboratorioId) {
        return equipoDAO.listarPorLaboratorio(laboratorioId);
    }

    public void crearEquipo(Laboratorio laboratorio, String codigo, String nombre) {
        if (laboratorio == null) {
            throw new NegocioException("Elige un laboratorio.");
        }
        String c = texto(codigo, "El código del equipo", 20);
        String n = texto(nombre, "El nombre del equipo", 100);
        try {
            equipoDAO.insertar(laboratorio.id(), c, n);
        } catch (DatosException e) {
            throw traducir(e, "Ya existe un equipo con el código " + c + ".");
        }
    }

    public void actualizarEquipo(int equipoId, String nombre) {
        equipoDAO.actualizarNombre(equipoId, texto(nombre, "El nombre del equipo", 100));
    }

    public void setEquipoActivo(int equipoId, boolean activo) {
        equipoDAO.setActivo(equipoId, activo);
    }

    // ---- validaciones ----

    private record Datos(String codigo, String nombre, String ubicacion, int capacidad) {
    }

    private static Datos validarLaboratorio(String codigo, String nombre, String ubicacion,
                                            String capacidad, Usuario encargado) {
        String c = texto(codigo, "El código", 10);
        String n = texto(nombre, "El nombre", 100);
        String u = ubicacion == null ? "" : ubicacion.trim();
        if (u.length() > 100) {
            throw new NegocioException("La ubicación no puede pasar de 100 caracteres.");
        }
        int cap;
        try {
            cap = Integer.parseInt(capacidad == null ? "" : capacidad.trim());
        } catch (NumberFormatException e) {
            throw new NegocioException("La capacidad debe ser un número entero.");
        }
        if (cap < 1 || cap > 255) {
            throw new NegocioException("La capacidad debe estar entre 1 y 255.");
        }
        if (encargado == null) {
            throw new NegocioException("Elige un encargado para el laboratorio.");
        }
        return new Datos(c, n, u.isEmpty() ? null : u, cap);
    }

    static String texto(String valor, String campo, int maximo) {
        String t = valor == null ? "" : valor.trim();
        if (t.isEmpty()) {
            throw new NegocioException(campo + " es obligatorio.");
        }
        if (t.length() > maximo) {
            throw new NegocioException(campo + " no puede pasar de " + maximo + " caracteres.");
        }
        return t;
    }

    static RuntimeException traducir(DatosException e, String mensajeDuplicado) {
        return e.esDuplicado() ? new NegocioException(mensajeDuplicado) : e;
    }
}
