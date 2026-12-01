package com.uni.reservalab.service;

import com.uni.reservalab.dao.DatosException;
import com.uni.reservalab.dao.EquipoDAO;
import com.uni.reservalab.dao.LaboratorioDAO;
import com.uni.reservalab.dao.ReservaDAO;
import com.uni.reservalab.dao.UsuarioDAO;
import com.uni.reservalab.model.CuentaUsuario;
import com.uni.reservalab.model.EstadoReserva;
import com.uni.reservalab.model.Laboratorio;
import com.uni.reservalab.model.Reserva;
import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.UsoHora;
import com.uni.reservalab.model.UsoLaboratorio;
import com.uni.reservalab.model.Usuario;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Datos y DAOs en memoria para probar los servicios sin base de datos. */
final class Fakes {

    static final ZoneId LIMA = ZoneId.of("America/Lima");
    /** "Ahora" de las pruebas: martes 1/12/2026, 10:00. */
    static final Clock RELOJ = Clock.fixed(Instant.parse("2026-12-01T15:00:00Z"), LIMA);
    static final LocalDate HOY = LocalDate.of(2026, 12, 1);
    static final LocalDate MANANA = HOY.plusDays(1);

    static final Usuario ESTUDIANTE = new Usuario(1, "Ana", "Perez", "ana@uni.pe", Rol.ESTUDIANTE, true, false);
    static final Usuario ESTUDIANTE_2 = new Usuario(2, "Luis", "Rojas", "luis@uni.pe", Rol.ESTUDIANTE, true, false);
    static final Usuario ENCARGADO = new Usuario(10, "Elena", "Soto", "elena@uni.edu.pe", Rol.ENCARGADO, true, false);
    static final Usuario OTRO_ENCARGADO = new Usuario(11, "Raul", "Diaz", "raul@uni.edu.pe", Rol.ENCARGADO, true, false);
    static final Usuario ADMIN = new Usuario(20, "Admin", "Demo", "admin@uni.edu.pe", Rol.ADMINISTRADOR, true, false);

    static final Laboratorio LAB = new Laboratorio(1, "LAB-01", "Circuitos", "Pabellon A", 30, 10, "Elena Soto", true);
    static final Laboratorio LAB_INACTIVO = new Laboratorio(2, "LAB-02", "Digital", "Pabellon A", 25, 10, "Elena Soto", false);

    private Fakes() {
    }

    static final class LaboratorioFake extends LaboratorioDAO {
        final Map<Integer, Laboratorio> labs = new HashMap<>();
        final List<String> insertados = new ArrayList<>();
        boolean duplicado;

        LaboratorioFake() {
            labs.put(LAB.id(), LAB);
            labs.put(LAB_INACTIVO.id(), LAB_INACTIVO);
        }

        @Override
        public Optional<Laboratorio> porId(int id) {
            return Optional.ofNullable(labs.get(id));
        }

        @Override
        public List<Laboratorio> listar(boolean soloActivos) {
            return labs.values().stream().filter(l -> !soloActivos || l.activo()).toList();
        }

        @Override
        public void insertar(String codigo, String nombre, String ubicacion, int capacidad, int encargadoId) {
            if (duplicado) {
                throw new DatosException("dup", null, true);
            }
            insertados.add(codigo + "|" + nombre + "|" + ubicacion + "|" + capacidad + "|" + encargadoId);
        }
    }

    static final class ReservaFake extends ReservaDAO {
        final Map<Integer, Reserva> reservas = new HashMap<>();
        int siguiente = 100;
        boolean duplicadoAlAprobar;

        Reserva agregar(int estudianteId, int labId, LocalDate fecha, int hora, EstadoReserva estado) {
            Reserva r = new Reserva(siguiente++, estudianteId, "Estudiante " + estudianteId, labId, "LAB-01",
                    "Circuitos", fecha, LocalTime.of(hora, 0), LocalTime.of(hora + 1, 0), estado, null);
            reservas.put(r.id(), r);
            return r;
        }

        @Override
        public Optional<Reserva> porId(int id) {
            return Optional.ofNullable(reservas.get(id));
        }

        @Override
        public List<Reserva> porEstudiante(int estudianteId) {
            return reservas.values().stream().filter(r -> r.estudianteId() == estudianteId).toList();
        }

        @Override
        public List<Reserva> pendientes(Integer encargadoId) {
            return reservas.values().stream().filter(r -> r.estado() == EstadoReserva.PENDIENTE).toList();
        }

        @Override
        public Set<LocalTime> horasAprobadas(int laboratorioId, LocalDate fecha) {
            Set<LocalTime> horas = new HashSet<>();
            for (Reserva r : reservas.values()) {
                if (r.laboratorioId() == laboratorioId && r.fecha().equals(fecha)
                        && r.estado() == EstadoReserva.APROBADA) {
                    horas.add(r.horaInicio());
                }
            }
            return horas;
        }

        @Override
        public Map<LocalTime, EstadoReserva> horasDeEstudiante(int estudianteId, int laboratorioId, LocalDate fecha) {
            Map<LocalTime, EstadoReserva> mapa = new HashMap<>();
            for (Reserva r : reservas.values()) {
                if (r.estudianteId() == estudianteId && r.laboratorioId() == laboratorioId
                        && r.fecha().equals(fecha)
                        && (r.estado() == EstadoReserva.PENDIENTE || r.estado() == EstadoReserva.APROBADA)) {
                    mapa.put(r.horaInicio(), r.estado());
                }
            }
            return mapa;
        }

        @Override
        public boolean estudianteTieneReservaEn(int estudianteId, LocalDate fecha, LocalTime horaInicio) {
            return reservas.values().stream().anyMatch(r -> r.estudianteId() == estudianteId
                    && r.fecha().equals(fecha) && r.horaInicio().equals(horaInicio)
                    && (r.estado() == EstadoReserva.PENDIENTE || r.estado() == EstadoReserva.APROBADA));
        }

        @Override
        public int insertar(int estudianteId, int laboratorioId, LocalDate fecha, LocalTime ini, LocalTime fin) {
            Reserva r = agregar(estudianteId, laboratorioId, fecha, ini.getHour(), EstadoReserva.PENDIENTE);
            return r.id();
        }

        @Override
        public boolean cambiarEstado(int reservaId, EstadoReserva nuevo, String motivo,
                                     Integer decididoPor, EstadoReserva esperado) {
            Reserva r = reservas.get(reservaId);
            if (r == null || r.estado() != esperado) {
                return false;
            }
            reservas.put(reservaId, r.conEstado(nuevo, motivo));
            return true;
        }

        @Override
        public Optional<List<Integer>> aprobar(int reservaId, int decididoPorId) {
            if (duplicadoAlAprobar) {
                throw new DatosException("dup", null, true);
            }
            Reserva r = reservas.get(reservaId);
            if (r == null || r.estado() != EstadoReserva.PENDIENTE) {
                return Optional.empty();
            }
            reservas.put(reservaId, r.conEstado(EstadoReserva.APROBADA, null));
            List<Integer> rechazadas = new ArrayList<>();
            for (Reserva otra : new ArrayList<>(reservas.values())) {
                if (otra.id() != reservaId && otra.estado() == EstadoReserva.PENDIENTE
                        && otra.laboratorioId() == r.laboratorioId() && otra.fecha().equals(r.fecha())
                        && otra.horaInicio().equals(r.horaInicio())) {
                    reservas.put(otra.id(), otra.conEstado(EstadoReserva.RECHAZADA, MOTIVO_COMPETENCIA));
                    rechazadas.add(otra.id());
                }
            }
            return Optional.of(rechazadas);
        }

        List<UsoLaboratorio> uso = new ArrayList<>();

        @Override
        public List<UsoLaboratorio> usoPorLaboratorio(LocalDate desde, LocalDate hasta) {
            return uso;
        }

        @Override
        public List<UsoHora> usoPorHora(LocalDate desde, LocalDate hasta) {
            return List.of(new UsoHora(9, 2));
        }
    }

    static final class UsuarioFake extends UsuarioDAO {
        final Map<String, CuentaUsuario> cuentas = new HashMap<>();
        int fallosRegistrados;
        int reinicios;
        String ultimoHashInsertado;
        boolean duplicado;
        final List<String> cambios = new ArrayList<>();

        void agregar(Usuario u, String clave, int intentos) {
            cuentas.put(u.correo(), new CuentaUsuario(u, PasswordHasher.hash(clave), intentos));
        }

        @Override
        public Optional<CuentaUsuario> buscarCuentaPorCorreo(String correo) {
            return Optional.ofNullable(cuentas.get(correo));
        }

        @Override
        public void registrarFallo(int usuarioId, int maximoIntentos) {
            fallosRegistrados++;
        }

        @Override
        public void reiniciarFallos(int usuarioId) {
            reinicios++;
        }

        @Override
        public void setActivo(int usuarioId, boolean activo) {
            cambios.add("activo " + usuarioId + "=" + activo);
        }

        @Override
        public void desbloquear(int usuarioId) {
            cambios.add("desbloquear " + usuarioId);
        }

        @Override
        public int insertar(String nombres, String apellidos, String correo, String passwordHash, Rol rol) {
            if (duplicado) {
                throw new DatosException("dup", null, true);
            }
            ultimoHashInsertado = passwordHash;
            return 1;
        }
    }

    static final class EquipoFake extends EquipoDAO {
    }
}
