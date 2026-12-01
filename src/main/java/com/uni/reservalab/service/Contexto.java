package com.uni.reservalab.service;

import com.uni.reservalab.dao.EquipoDAO;
import com.uni.reservalab.dao.LaboratorioDAO;
import com.uni.reservalab.dao.ReservaDAO;
import com.uni.reservalab.dao.UsuarioDAO;

import java.time.Clock;

/** Crea y comparte los servicios de la aplicación. Los controladores los obtienen de aquí. */
public final class Contexto {

    private static final UsuarioDAO USUARIO_DAO = new UsuarioDAO();
    private static final LaboratorioDAO LABORATORIO_DAO = new LaboratorioDAO();
    private static final EquipoDAO EQUIPO_DAO = new EquipoDAO();
    private static final ReservaDAO RESERVA_DAO = new ReservaDAO();

    private static final AuthService AUTH = new AuthService(USUARIO_DAO);
    private static final ReservaService RESERVAS =
            new ReservaService(RESERVA_DAO, LABORATORIO_DAO, new NotificadorLog(), Clock.systemDefaultZone());
    private static final CatalogoService CATALOGO = new CatalogoService(LABORATORIO_DAO, EQUIPO_DAO, USUARIO_DAO);
    private static final UsuarioService USUARIOS = new UsuarioService(USUARIO_DAO);
    private static final ReporteService REPORTES = new ReporteService(RESERVA_DAO);

    private Contexto() {
    }

    public static AuthService auth() {
        return AUTH;
    }

    public static ReservaService reservas() {
        return RESERVAS;
    }

    public static CatalogoService catalogo() {
        return CATALOGO;
    }

    public static UsuarioService usuarios() {
        return USUARIOS;
    }

    public static ReporteService reportes() {
        return REPORTES;
    }
}
