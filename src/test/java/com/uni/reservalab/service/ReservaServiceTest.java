package com.uni.reservalab.service;

import com.uni.reservalab.model.EstadoHorario;
import com.uni.reservalab.model.EstadoReserva;
import com.uni.reservalab.model.Horario;
import com.uni.reservalab.model.Reserva;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static com.uni.reservalab.service.Fakes.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ReservaServiceTest {

    private ReservaFake reservas;
    private List<String> avisos;
    private ReservaService servicio;

    @BeforeEach
    void preparar() {
        reservas = new ReservaFake();
        avisos = new ArrayList<>();
        servicio = new ReservaService(reservas, new LaboratorioFake(),
                (reserva, mensaje) -> avisos.add(reserva.estudianteId() + ": " + mensaje), RELOJ);
    }

    private String mensaje(Runnable accion) {
        return assertThrows(NegocioException.class, accion::run).getMessage();
    }

    // ---- CU-01 ----

    @Test
    void horariosMarcaCadaBloqueSegunSuSituacion() {
        reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), HOY, 11, EstadoReserva.APROBADA);
        reservas.agregar(ESTUDIANTE.id(), LAB.id(), HOY, 12, EstadoReserva.APROBADA);
        reservas.agregar(ESTUDIANTE.id(), LAB.id(), HOY, 13, EstadoReserva.PENDIENTE);

        List<Horario> horarios = servicio.horarios(LAB.id(), HOY, ESTUDIANTE.id());

        assertEquals(15, horarios.size());
        assertEquals(LocalTime.of(7, 0), horarios.get(0).inicio());
        assertEquals(LocalTime.of(22, 0), horarios.get(14).fin());
        assertEquals(EstadoHorario.PASADO, horarios.get(0).estado());   // 7:00
        assertEquals(EstadoHorario.PASADO, horarios.get(3).estado());   // 10:00 ya empezó
        assertEquals(EstadoHorario.OCUPADO, horarios.get(4).estado());  // 11:00 de otro
        assertEquals(EstadoHorario.MI_RESERVA, horarios.get(5).estado());
        assertEquals(EstadoHorario.MI_SOLICITUD, horarios.get(6).estado());
        assertEquals(EstadoHorario.LIBRE, horarios.get(7).estado());    // 14:00
    }

    @Test
    void horariosDeUnDiaFuturoEstanLibresSiNadaFueAprobado() {
        reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        List<Horario> horarios = servicio.horarios(LAB.id(), MANANA, ESTUDIANTE.id());
        assertTrue(horarios.stream().allMatch(h -> h.estado() == EstadoHorario.LIBRE));
    }

    // ---- CU-02 / CU-07 ----

    @Test
    void solicitarCreaUnaReservaPendiente() {
        Reserva r = servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(9, 0));
        assertEquals(EstadoReserva.PENDIENTE, r.estado());
        assertEquals(LocalTime.of(10, 0), r.horaFin());
        assertEquals(ESTUDIANTE.id(), r.estudianteId());
    }

    @Test
    void solicitarRechazaUnHorarioQueYaPaso() {
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), HOY, LocalTime.of(9, 0))).contains("pasó"));
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), HOY, LocalTime.of(10, 0))).contains("pasó"));
        assertEquals(LocalTime.of(11, 0),
                servicio.solicitar(ESTUDIANTE, LAB.id(), HOY, LocalTime.of(11, 0)).horaInicio());
    }

    @Test
    void solicitarRechazaUnHorarioYaAprobado() {
        reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), MANANA, 9, EstadoReserva.APROBADA);
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(9, 0)))
                .contains("ya fue aprobado"));
    }

    @Test
    void solicitarPermiteCompetirPorUnHorarioSoloPendiente() {
        reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        assertEquals(EstadoReserva.PENDIENTE,
                servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(9, 0)).estado());
    }

    @Test
    void solicitarRechazaDosSolicitudesDelMismoEstudianteEnLaMismaHora() {
        servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(9, 0));
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(9, 0)))
                .contains("Ya tienes"));
    }

    @Test
    void solicitarRechazaHorariosFueraDeLas7a22OQueNoSonHoraExacta() {
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(6, 0))).contains("bloque"));
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(22, 0))).contains("bloque"));
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB.id(), MANANA, LocalTime.of(10, 30))).contains("bloque"));
    }

    @Test
    void soloLosEstudiantesPuedenSolicitar() {
        assertTrue(mensaje(() -> servicio.solicitar(ENCARGADO, LAB.id(), MANANA, LocalTime.of(9, 0)))
                .contains("estudiantes"));
    }

    @Test
    void noSeReservaUnLaboratorioInactivoOInexistente() {
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, LAB_INACTIVO.id(), MANANA, LocalTime.of(9, 0)))
                .contains("no está disponible"));
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE, 999, MANANA, LocalTime.of(9, 0)))
                .contains("no existe"));
    }

    // ---- CU-03 ----

    @Test
    void elEstudiantePuedeCancelarSuReservaFutura() {
        Reserva pendiente = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        Reserva aprobada = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 10, EstadoReserva.APROBADA);
        servicio.cancelar(ESTUDIANTE, pendiente.id());
        servicio.cancelar(ESTUDIANTE, aprobada.id());
        assertEquals(EstadoReserva.CANCELADA, reservas.porId(pendiente.id()).orElseThrow().estado());
        assertEquals(EstadoReserva.CANCELADA, reservas.porId(aprobada.id()).orElseThrow().estado());
        // el horario aprobado vuelve a quedar libre
        assertFalse(reservas.horasAprobadas(LAB.id(), MANANA).contains(LocalTime.of(10, 0)));
    }

    @Test
    void noSePuedeCancelarLoAjenoLoYaEmpezadoNiLoYaAtendido() {
        Reserva ajena = reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        Reserva empezada = reservas.agregar(ESTUDIANTE.id(), LAB.id(), HOY, 10, EstadoReserva.APROBADA);
        Reserva rechazada = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 11, EstadoReserva.RECHAZADA);
        assertTrue(mensaje(() -> servicio.cancelar(ESTUDIANTE, ajena.id())).contains("propias"));
        assertTrue(mensaje(() -> servicio.cancelar(ESTUDIANTE, empezada.id())).contains("ya empezó"));
        assertTrue(mensaje(() -> servicio.cancelar(ESTUDIANTE, rechazada.id())).contains("pendientes o aprobadas"));
        assertTrue(mensaje(() -> servicio.cancelar(ESTUDIANTE, 999)).contains("no existe"));
    }

    // ---- CU-04 / CU-08 / CU-09 ----

    @Test
    void aprobarBloqueaElHorarioRechazaLasCompetidorasYNotifica() {
        Reserva ganadora = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        Reserva competidora = reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        Reserva otraHora = reservas.agregar(ESTUDIANTE_2.id(), LAB.id(), MANANA, 10, EstadoReserva.PENDIENTE);

        servicio.aprobar(ENCARGADO, ganadora.id());

        assertEquals(EstadoReserva.APROBADA, reservas.porId(ganadora.id()).orElseThrow().estado());
        Reserva perdedora = reservas.porId(competidora.id()).orElseThrow();
        assertEquals(EstadoReserva.RECHAZADA, perdedora.estado());
        assertEquals("El horario fue asignado a otra solicitud.", perdedora.motivoRechazo());
        assertEquals(EstadoReserva.PENDIENTE, reservas.porId(otraHora.id()).orElseThrow().estado());
        assertEquals(2, avisos.size());
        assertTrue(avisos.get(0).startsWith("1: ") && avisos.get(0).contains("aprobada"));
        assertTrue(avisos.get(1).startsWith("2: ") && avisos.get(1).contains("rechazada"));
    }

    @Test
    void despuesDeAprobarNadieMasPuedeSolicitarEseHorario() {
        Reserva r = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        servicio.aprobar(ENCARGADO, r.id());
        assertTrue(mensaje(() -> servicio.solicitar(ESTUDIANTE_2, LAB.id(), MANANA, LocalTime.of(9, 0)))
                .contains("ya fue aprobado"));
    }

    @Test
    void soloElEncargadoDelLaboratorioOUnAdministradorPuedenAprobar() {
        Reserva r = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        assertTrue(mensaje(() -> servicio.aprobar(OTRO_ENCARGADO, r.id())).contains("otro encargado"));
        assertTrue(mensaje(() -> servicio.aprobar(ESTUDIANTE, r.id())).contains("permiso"));
        servicio.aprobar(ADMIN, r.id());
        assertEquals(EstadoReserva.APROBADA, reservas.porId(r.id()).orElseThrow().estado());
    }

    @Test
    void noSeAtiendeDosVecesLaMismaSolicitudNiUnaQueYaPaso() {
        Reserva r = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        servicio.aprobar(ENCARGADO, r.id());
        assertTrue(mensaje(() -> servicio.aprobar(ENCARGADO, r.id())).contains("ya fue atendida"));

        Reserva vieja = reservas.agregar(ESTUDIANTE.id(), LAB.id(), HOY, 8, EstadoReserva.PENDIENTE);
        assertTrue(mensaje(() -> servicio.aprobar(ENCARGADO, vieja.id())).contains("ya pasó"));
    }

    @Test
    void siLaBaseDeDatosDetectaDobleBloqueoSeExplicaAlUsuario() {
        Reserva r = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        reservas.duplicadoAlAprobar = true;
        assertTrue(mensaje(() -> servicio.aprobar(ENCARGADO, r.id())).contains("Ya existe una reserva aprobada"));
    }

    @Test
    void rechazarExigeMotivoYLoGuarda() {
        Reserva r = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        assertTrue(mensaje(() -> servicio.rechazar(ENCARGADO, r.id(), "  ")).contains("motivo"));
        assertTrue(mensaje(() -> servicio.rechazar(ENCARGADO, r.id(), null)).contains("motivo"));
        assertTrue(mensaje(() -> servicio.rechazar(ENCARGADO, r.id(), "x".repeat(201))).contains("200"));

        servicio.rechazar(ENCARGADO, r.id(), "  Laboratorio en mantenimiento ");

        Reserva guardada = reservas.porId(r.id()).orElseThrow();
        assertEquals(EstadoReserva.RECHAZADA, guardada.estado());
        assertEquals("Laboratorio en mantenimiento", guardada.motivoRechazo());
        assertEquals(1, avisos.size());
        assertTrue(avisos.get(0).contains("Laboratorio en mantenimiento"));
    }

    @Test
    void rechazarUnaSolicitudAjenaOYaAtendidaFalla() {
        Reserva r = reservas.agregar(ESTUDIANTE.id(), LAB.id(), MANANA, 9, EstadoReserva.PENDIENTE);
        assertTrue(mensaje(() -> servicio.rechazar(OTRO_ENCARGADO, r.id(), "no")).contains("otro encargado"));
        servicio.rechazar(ENCARGADO, r.id(), "no hay cupo");
        assertTrue(mensaje(() -> servicio.rechazar(ENCARGADO, r.id(), "otra vez")).contains("ya fue atendida"));
    }
}
