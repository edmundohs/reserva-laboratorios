package com.uni.reservalab.service;

import com.uni.reservalab.dao.DatosException;
import com.uni.reservalab.dao.LaboratorioDAO;
import com.uni.reservalab.dao.ReservaDAO;
import com.uni.reservalab.model.EstadoHorario;
import com.uni.reservalab.model.EstadoReserva;
import com.uni.reservalab.model.Horario;
import com.uni.reservalab.model.Laboratorio;
import com.uni.reservalab.model.Reserva;
import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.Usuario;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * Reglas de negocio de las reservas: consultar disponibilidad (CU-01), solicitar (CU-02),
 * cancelar (CU-03), aprobar o rechazar (CU-04), validar disponibilidad (CU-07),
 * notificar (CU-08) y registrar el motivo de rechazo (CU-09).
 * Los horarios son bloques fijos de una hora, de 7:00 a 22:00.
 */
public class ReservaService {

    public static final int HORA_APERTURA = 7;
    public static final int HORA_CIERRE = 22;
    public static final int MAX_MOTIVO = 200;

    private final ReservaDAO reservaDAO;
    private final LaboratorioDAO laboratorioDAO;
    private final Notificador notificador;
    private final Clock reloj;

    public ReservaService(ReservaDAO reservaDAO, LaboratorioDAO laboratorioDAO,
                          Notificador notificador, Clock reloj) {
        this.reservaDAO = reservaDAO;
        this.laboratorioDAO = laboratorioDAO;
        this.notificador = notificador;
        this.reloj = reloj;
    }

    // ---------- CU-01 Consultar disponibilidad ----------

    public List<Horario> horarios(int laboratorioId, LocalDate fecha, int estudianteId) {
        Set<LocalTime> ocupadas = reservaDAO.horasAprobadas(laboratorioId, fecha);
        Map<LocalTime, EstadoReserva> propias = reservaDAO.horasDeEstudiante(estudianteId, laboratorioId, fecha);
        LocalDateTime ahora = LocalDateTime.now(reloj);

        List<Horario> lista = new ArrayList<>();
        for (int h = HORA_APERTURA; h < HORA_CIERRE; h++) {
            LocalTime inicio = LocalTime.of(h, 0);
            EstadoReserva propia = propias.get(inicio);
            EstadoHorario estado;
            if (!fecha.atTime(inicio).isAfter(ahora)) {
                estado = EstadoHorario.PASADO;
            } else if (ocupadas.contains(inicio)) {
                estado = propia == EstadoReserva.APROBADA ? EstadoHorario.MI_RESERVA : EstadoHorario.OCUPADO;
            } else if (propia == EstadoReserva.PENDIENTE) {
                estado = EstadoHorario.MI_SOLICITUD;
            } else {
                estado = EstadoHorario.LIBRE;
            }
            lista.add(new Horario(inicio, inicio.plusHours(1), estado));
        }
        return lista;
    }

    // ---------- CU-02 Solicitar reserva (incluye CU-07 Validar disponibilidad) ----------

    public Reserva solicitar(Usuario estudiante, int laboratorioId, LocalDate fecha, LocalTime inicio) {
        if (estudiante.rol() != Rol.ESTUDIANTE) {
            throw new NegocioException("Solo los estudiantes pueden solicitar reservas.");
        }
        Laboratorio lab = laboratorioDAO.porId(laboratorioId)
                .orElseThrow(() -> new NegocioException("El laboratorio no existe."));
        if (!lab.activo()) {
            throw new NegocioException("El laboratorio " + lab.codigo() + " no está disponible para reservas.");
        }
        validarBloque(inicio);
        if (!fecha.atTime(inicio).isAfter(LocalDateTime.now(reloj))) {
            throw new NegocioException("No puedes reservar un horario que ya pasó.");
        }
        // CU-07: validar disponibilidad
        if (reservaDAO.horasAprobadas(laboratorioId, fecha).contains(inicio)) {
            throw new NegocioException("Ese horario ya fue aprobado para otra persona. Elige otro.");
        }
        if (reservaDAO.estudianteTieneReservaEn(estudiante.id(), fecha, inicio)) {
            throw new NegocioException("Ya tienes una solicitud o una reserva en ese horario.");
        }
        int id = reservaDAO.insertar(estudiante.id(), laboratorioId, fecha, inicio, inicio.plusHours(1));
        return reservaDAO.porId(id).orElseThrow(() -> new NegocioException("No se pudo registrar la solicitud."));
    }

    // ---------- CU-03 Cancelar reserva ----------

    public void cancelar(Usuario estudiante, int reservaId) {
        Reserva r = reservaDAO.porId(reservaId)
                .orElseThrow(() -> new NegocioException("La reserva no existe."));
        if (r.estudianteId() != estudiante.id()) {
            throw new NegocioException("Solo puedes cancelar tus propias reservas.");
        }
        if (r.estado() != EstadoReserva.PENDIENTE && r.estado() != EstadoReserva.APROBADA) {
            throw new NegocioException("Solo se pueden cancelar reservas pendientes o aprobadas.");
        }
        if (!r.inicio().isAfter(LocalDateTime.now(reloj))) {
            throw new NegocioException("No se puede cancelar una reserva que ya empezó o ya pasó.");
        }
        if (!reservaDAO.cambiarEstado(reservaId, EstadoReserva.CANCELADA, null, null, r.estado())) {
            throw new NegocioException("La reserva cambió de estado. Actualiza la lista e inténtalo de nuevo.");
        }
    }

    public List<Reserva> misReservas(Usuario estudiante) {
        return reservaDAO.porEstudiante(estudiante.id());
    }

    // ---------- CU-04 Aprobar o rechazar solicitud ----------

    public List<Reserva> pendientes(Usuario decisor) {
        exigirDecisor(decisor);
        return reservaDAO.pendientes(decisor.rol() == Rol.ADMINISTRADOR ? null : decisor.id());
    }

    public List<Reserva> atendidas(Usuario decisor) {
        exigirDecisor(decisor);
        return reservaDAO.atendidas(decisor.rol() == Rol.ADMINISTRADOR ? null : decisor.id());
    }

    public void aprobar(Usuario decisor, int reservaId) {
        Reserva r = reservaPendienteDecidible(decisor, reservaId);
        if (!r.inicio().isAfter(LocalDateTime.now(reloj))) {
            throw new NegocioException("Esa solicitud corresponde a un horario que ya pasó. Puedes rechazarla.");
        }
        Optional<List<Integer>> resultado;
        try {
            resultado = reservaDAO.aprobar(reservaId, decisor.id());
        } catch (DatosException e) {
            if (e.esDuplicado()) {
                throw new NegocioException("Ya existe una reserva aprobada para ese laboratorio, fecha y hora.");
            }
            throw e;
        }
        if (resultado.isEmpty()) {
            throw new NegocioException("La solicitud ya no está pendiente. Actualiza la lista.");
        }
        // CU-08: notificar el resultado
        notificador.notificar(r.conEstado(EstadoReserva.APROBADA, null),
                "Tu reserva de " + r.laboratorioCodigo() + " el " + r.fecha() + " a las " + r.horaInicio()
                        + " fue aprobada.");
        for (int id : resultado.get()) {
            reservaDAO.porId(id).ifPresent(otra -> notificador.notificar(otra,
                    "Tu solicitud fue rechazada: " + ReservaDAO.MOTIVO_COMPETENCIA));
        }
    }

    /** CU-04 con CU-09: el motivo del rechazo es obligatorio. */
    public void rechazar(Usuario decisor, int reservaId, String motivo) {
        String texto = motivo == null ? "" : motivo.trim();
        if (texto.isEmpty()) {
            throw new NegocioException("Indica el motivo del rechazo.");
        }
        if (texto.length() > MAX_MOTIVO) {
            throw new NegocioException("El motivo no puede pasar de " + MAX_MOTIVO + " caracteres.");
        }
        Reserva r = reservaPendienteDecidible(decisor, reservaId);
        if (!reservaDAO.cambiarEstado(reservaId, EstadoReserva.RECHAZADA, texto, decisor.id(), EstadoReserva.PENDIENTE)) {
            throw new NegocioException("La solicitud ya no está pendiente. Actualiza la lista.");
        }
        notificador.notificar(r.conEstado(EstadoReserva.RECHAZADA, texto),
                "Tu solicitud de " + r.laboratorioCodigo() + " fue rechazada. Motivo: " + texto);
    }

    // ---------- utilidades internas ----------

    private static void validarBloque(LocalTime inicio) {
        boolean entero = inicio.getMinute() == 0 && inicio.getSecond() == 0;
        if (!entero || inicio.getHour() < HORA_APERTURA || inicio.getHour() >= HORA_CIERRE) {
            throw new NegocioException("El horario debe ser un bloque de una hora entre las "
                    + HORA_APERTURA + ":00 y las " + HORA_CIERRE + ":00.");
        }
    }

    private static void exigirDecisor(Usuario u) {
        if (u.rol() != Rol.ENCARGADO && u.rol() != Rol.ADMINISTRADOR) {
            throw new NegocioException("No tienes permiso para atender solicitudes.");
        }
    }

    private Reserva reservaPendienteDecidible(Usuario decisor, int reservaId) {
        exigirDecisor(decisor);
        Reserva r = reservaDAO.porId(reservaId)
                .orElseThrow(() -> new NegocioException("La solicitud no existe."));
        if (r.estado() != EstadoReserva.PENDIENTE) {
            throw new NegocioException("La solicitud ya fue atendida.");
        }
        if (decisor.rol() == Rol.ENCARGADO) {
            Laboratorio lab = laboratorioDAO.porId(r.laboratorioId())
                    .orElseThrow(() -> new NegocioException("El laboratorio no existe."));
            if (lab.encargadoId() != decisor.id()) {
                throw new NegocioException("Esa solicitud corresponde a un laboratorio de otro encargado.");
            }
        }
        return r;
    }
}
