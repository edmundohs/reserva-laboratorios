package com.uni.reservalab.dao;

import com.uni.reservalab.model.EstadoReserva;
import com.uni.reservalab.model.Reserva;
import com.uni.reservalab.model.UsoHora;
import com.uni.reservalab.model.UsoLaboratorio;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Time;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Acceso a datos de Reserva. Usa PreparedStatement en todas las consultas. */
public class ReservaDAO {

    public static final String MOTIVO_COMPETENCIA = "El horario fue asignado a otra solicitud.";

    private static final String SELECT =
            "SELECT r.ReservaID, r.EstudianteID, u.nombres + ' ' + u.apellidos AS estudiante, "
          + "r.LaboratorioID, l.codigo, l.nombre AS laboratorio, r.fecha, r.horaInicio, r.horaFin, "
          + "r.estado, r.motivoRechazo "
          + "FROM Reserva r "
          + "JOIN Usuario u ON u.UsuarioID = r.EstudianteID "
          + "JOIN Laboratorio l ON l.LaboratorioID = r.LaboratorioID ";

    // ---------- consultas ----------

    public Optional<Reserva> porId(int id) {
        List<Reserva> lista = consultar(SELECT + "WHERE r.ReservaID = ?", id);
        return lista.isEmpty() ? Optional.empty() : Optional.of(lista.get(0));
    }

    public List<Reserva> porEstudiante(int estudianteId) {
        return consultar(SELECT + "WHERE r.EstudianteID = ? ORDER BY r.fecha DESC, r.horaInicio DESC",
                estudianteId);
    }

    /** Solicitudes pendientes. Si encargadoId es null, de todos los laboratorios. */
    public List<Reserva> pendientes(Integer encargadoId) {
        String filtro = encargadoId == null ? "" : "AND l.EncargadoID = ? ";
        String sql = SELECT + "WHERE r.estado = 'Pendiente' " + filtro + "ORDER BY r.fecha, r.horaInicio";
        return encargadoId == null ? consultar(sql) : consultar(sql, encargadoId);
    }

    /** Solicitudes ya atendidas (aprobadas, rechazadas o canceladas), las 200 más recientes. */
    public List<Reserva> atendidas(Integer encargadoId) {
        String filtro = encargadoId == null ? "" : "AND l.EncargadoID = ? ";
        String sql = SELECT + "WHERE r.estado <> 'Pendiente' " + filtro
                + "ORDER BY r.fecha DESC, r.horaInicio DESC";
        List<Reserva> todas = encargadoId == null ? consultar(sql) : consultar(sql, encargadoId);
        return todas.size() > 200 ? new ArrayList<>(todas.subList(0, 200)) : todas;
    }

    /** Horas de inicio con una reserva aprobada en ese laboratorio y fecha. */
    public Set<LocalTime> horasAprobadas(int laboratorioId, LocalDate fecha) {
        String sql = "SELECT horaInicio FROM Reserva WHERE LaboratorioID = ? AND fecha = ? AND estado = 'Aprobada'";
        Set<LocalTime> horas = new HashSet<>();
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, laboratorioId);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    horas.add(rs.getTime("horaInicio").toLocalTime());
                }
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
        return horas;
    }

    /** Reservas pendientes o aprobadas del estudiante en ese laboratorio y fecha, por hora de inicio. */
    public Map<LocalTime, EstadoReserva> horasDeEstudiante(int estudianteId, int laboratorioId, LocalDate fecha) {
        String sql = "SELECT horaInicio, estado FROM Reserva WHERE EstudianteID = ? AND LaboratorioID = ? "
                + "AND fecha = ? AND estado IN ('Pendiente', 'Aprobada')";
        Map<LocalTime, EstadoReserva> mapa = new HashMap<>();
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, estudianteId);
            ps.setInt(2, laboratorioId);
            ps.setDate(3, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    LocalTime hora = rs.getTime("horaInicio").toLocalTime();
                    EstadoReserva estado = EstadoReserva.desdeBd(rs.getString("estado"));
                    // si hubiera ambas, prevalece la aprobada
                    mapa.merge(hora, estado, (a, b) -> a == EstadoReserva.APROBADA ? a : b);
                }
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
        return mapa;
    }

    /** ¿El estudiante ya tiene una reserva pendiente o aprobada a esa fecha y hora, en cualquier laboratorio? */
    public boolean estudianteTieneReservaEn(int estudianteId, LocalDate fecha, LocalTime horaInicio) {
        String sql = "SELECT COUNT(*) FROM Reserva WHERE EstudianteID = ? AND fecha = ? AND horaInicio = CAST(? AS TIME(0)) "
                + "AND estado IN ('Pendiente', 'Aprobada')";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, estudianteId);
            ps.setDate(2, Date.valueOf(fecha));
            ps.setTime(3, Time.valueOf(horaInicio));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    // ---------- cambios ----------

    public int insertar(int estudianteId, int laboratorioId, LocalDate fecha, LocalTime horaInicio, LocalTime horaFin) {
        String sql = "INSERT INTO Reserva (EstudianteID, LaboratorioID, fecha, horaInicio, horaFin) "
                + "VALUES (?, ?, ?, CAST(? AS TIME(0)), CAST(? AS TIME(0)))";
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, estudianteId);
            ps.setInt(2, laboratorioId);
            ps.setDate(3, Date.valueOf(fecha));
            ps.setTime(4, Time.valueOf(horaInicio));
            ps.setTime(5, Time.valueOf(horaFin));
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    /**
     * Cambia el estado de una reserva solo si todavía está en el estado esperado.
     * Se usa para cancelar y rechazar. Devuelve false si otro usuario ya la había cambiado.
     */
    public boolean cambiarEstado(int reservaId, EstadoReserva nuevo, String motivo,
                                 Integer decididoPorId, EstadoReserva esperado) {
        String sql = "UPDATE Reserva SET estado = ?, motivoRechazo = ?, fechaDecision = GETDATE(), "
                + "DecididoPorID = ? WHERE ReservaID = ? AND estado = ?";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, nuevo.valorBd());
            ps.setString(2, motivo);
            if (decididoPorId == null) {
                ps.setNull(3, java.sql.Types.INTEGER);
            } else {
                ps.setInt(3, decididoPorId);
            }
            ps.setInt(4, reservaId);
            ps.setString(5, esperado.valorBd());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    /**
     * Aprueba una solicitud pendiente y rechaza, en la misma transacción, las demás solicitudes
     * pendientes del mismo laboratorio, fecha y hora. Devuelve los ids de las rechazadas, o
     * Optional.empty() si la solicitud ya no estaba pendiente.
     * Si ya existe otra reserva aprobada en ese horario, el índice único UX_Reserva_Aprobada
     * hace fallar la operación con una DatosException con esDuplicado() verdadero.
     */
    public Optional<List<Integer>> aprobar(int reservaId, int decididoPorId) {
        String leer = "SELECT LaboratorioID, fecha, horaInicio FROM Reserva WHERE ReservaID = ? AND estado = 'Pendiente'";
        String aprobar = "UPDATE Reserva SET estado = 'Aprobada', motivoRechazo = NULL, fechaDecision = GETDATE(), "
                + "DecididoPorID = ? WHERE ReservaID = ? AND estado = 'Pendiente'";
        String buscarCompetidoras = "SELECT ReservaID FROM Reserva WHERE LaboratorioID = ? AND fecha = ? "
                + "AND horaInicio = CAST(? AS TIME(0)) AND estado = 'Pendiente' AND ReservaID <> ?";
        String rechazar = "UPDATE Reserva SET estado = 'Rechazada', motivoRechazo = ?, fechaDecision = GETDATE(), "
                + "DecididoPorID = ? WHERE ReservaID = ? AND estado = 'Pendiente'";

        try (Connection cn = Conexion.obtener()) {
            cn.setAutoCommit(false);
            try {
                int laboratorioId;
                Date fecha;
                Time hora;
                try (PreparedStatement ps = cn.prepareStatement(leer)) {
                    ps.setInt(1, reservaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (!rs.next()) {
                            cn.rollback();
                            return Optional.empty();
                        }
                        laboratorioId = rs.getInt("LaboratorioID");
                        fecha = rs.getDate("fecha");
                        hora = rs.getTime("horaInicio");
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(aprobar)) {
                    ps.setInt(1, decididoPorId);
                    ps.setInt(2, reservaId);
                    if (ps.executeUpdate() == 0) {
                        cn.rollback();
                        return Optional.empty();
                    }
                }
                List<Integer> rechazadas = new ArrayList<>();
                try (PreparedStatement ps = cn.prepareStatement(buscarCompetidoras)) {
                    ps.setInt(1, laboratorioId);
                    ps.setDate(2, fecha);
                    ps.setTime(3, hora);
                    ps.setInt(4, reservaId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            rechazadas.add(rs.getInt(1));
                        }
                    }
                }
                try (PreparedStatement ps = cn.prepareStatement(rechazar)) {
                    for (int id : rechazadas) {
                        ps.setString(1, MOTIVO_COMPETENCIA);
                        ps.setInt(2, decididoPorId);
                        ps.setInt(3, id);
                        ps.executeUpdate();
                    }
                }
                cn.commit();
                return Optional.of(rechazadas);
            } catch (SQLException e) {
                cn.rollback();
                throw e;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    // ---------- reportes (CU-06) ----------

    public List<UsoLaboratorio> usoPorLaboratorio(LocalDate desde, LocalDate hasta) {
        String sql = "SELECT l.codigo, l.nombre, "
                + "COALESCE(SUM(CASE WHEN r.estado = 'Aprobada'  THEN 1 ELSE 0 END), 0) AS aprobadas, "
                + "COALESCE(SUM(CASE WHEN r.estado = 'Pendiente' THEN 1 ELSE 0 END), 0) AS pendientes, "
                + "COALESCE(SUM(CASE WHEN r.estado = 'Rechazada' THEN 1 ELSE 0 END), 0) AS rechazadas, "
                + "COALESCE(SUM(CASE WHEN r.estado = 'Cancelada' THEN 1 ELSE 0 END), 0) AS canceladas, "
                + "COUNT(r.ReservaID) AS total "
                + "FROM Laboratorio l LEFT JOIN Reserva r "
                + "ON r.LaboratorioID = l.LaboratorioID AND r.fecha BETWEEN ? AND ? "
                + "GROUP BY l.LaboratorioID, l.codigo, l.nombre ORDER BY l.codigo";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                List<UsoLaboratorio> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new UsoLaboratorio(rs.getString("codigo"), rs.getString("nombre"),
                            rs.getInt("aprobadas"), rs.getInt("pendientes"), rs.getInt("rechazadas"),
                            rs.getInt("canceladas"), rs.getInt("total"), 0));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    public List<UsoHora> usoPorHora(LocalDate desde, LocalDate hasta) {
        String sql = "SELECT DATEPART(HOUR, horaInicio) AS hora, COUNT(*) AS aprobadas FROM Reserva "
                + "WHERE estado = 'Aprobada' AND fecha BETWEEN ? AND ? "
                + "GROUP BY DATEPART(HOUR, horaInicio) ORDER BY hora";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(desde));
            ps.setDate(2, Date.valueOf(hasta));
            try (ResultSet rs = ps.executeQuery()) {
                List<UsoHora> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new UsoHora(rs.getInt("hora"), rs.getInt("aprobadas")));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    // ---------- utilidades internas ----------

    private List<Reserva> consultar(String sql, Object... parametros) {
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<Reserva> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Reserva(
                            rs.getInt("ReservaID"),
                            rs.getInt("EstudianteID"),
                            rs.getString("estudiante"),
                            rs.getInt("LaboratorioID"),
                            rs.getString("codigo"),
                            rs.getString("laboratorio"),
                            rs.getDate("fecha").toLocalDate(),
                            rs.getTime("horaInicio").toLocalTime(),
                            rs.getTime("horaFin").toLocalTime(),
                            EstadoReserva.desdeBd(rs.getString("estado")),
                            rs.getString("motivoRechazo")));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }
}
