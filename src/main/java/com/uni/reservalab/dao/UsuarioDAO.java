package com.uni.reservalab.dao;

import com.uni.reservalab.model.CuentaUsuario;
import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.Usuario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de Usuario. Usa PreparedStatement en todas las consultas. */
public class UsuarioDAO {

    private static final String COLUMNAS =
            "UsuarioID, nombres, apellidos, correo, rol, activo, bloqueado";

    public Optional<CuentaUsuario> buscarCuentaPorCorreo(String correo) {
        String sql = "SELECT " + COLUMNAS + ", passwordHash, intentosFallidos FROM Usuario WHERE correo = ?";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return Optional.empty();
                }
                return Optional.of(new CuentaUsuario(
                        mapear(rs), rs.getString("passwordHash"), rs.getInt("intentosFallidos")));
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    /** Suma un intento fallido y bloquea la cuenta al llegar al máximo. */
    public void registrarFallo(int usuarioId, int maximoIntentos) {
        String sql = "UPDATE Usuario SET intentosFallidos = intentosFallidos + 1, "
                + "bloqueado = CASE WHEN intentosFallidos + 1 >= ? THEN 1 ELSE bloqueado END "
                + "WHERE UsuarioID = ?";
        ejecutar(sql, maximoIntentos, usuarioId);
    }

    public void reiniciarFallos(int usuarioId) {
        ejecutar("UPDATE Usuario SET intentosFallidos = 0 WHERE UsuarioID = ?", usuarioId);
    }

    public void desbloquear(int usuarioId) {
        ejecutar("UPDATE Usuario SET bloqueado = 0, intentosFallidos = 0 WHERE UsuarioID = ?", usuarioId);
    }

    public void setActivo(int usuarioId, boolean activo) {
        ejecutar("UPDATE Usuario SET activo = ? WHERE UsuarioID = ?", activo, usuarioId);
    }

    public List<Usuario> listar() {
        return consultar("SELECT " + COLUMNAS + " FROM Usuario ORDER BY apellidos, nombres");
    }

    public List<Usuario> listarActivosPorRol(Rol rol) {
        return consultar("SELECT " + COLUMNAS + " FROM Usuario WHERE activo = 1 AND rol = ? "
                + "ORDER BY apellidos, nombres", rol.valorBd());
    }

    public int insertar(String nombres, String apellidos, String correo, String passwordHash, Rol rol) {
        String sql = "INSERT INTO Usuario (nombres, apellidos, correo, passwordHash, rol) VALUES (?, ?, ?, ?, ?)";
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombres);
            ps.setString(2, apellidos);
            ps.setString(3, correo);
            ps.setString(4, passwordHash);
            ps.setString(5, rol.valorBd());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                rs.next();
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    // ---- utilidades internas ----

    private static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(
                rs.getInt("UsuarioID"),
                rs.getString("nombres"),
                rs.getString("apellidos"),
                rs.getString("correo"),
                Rol.desdeBd(rs.getString("rol")),
                rs.getBoolean("activo"),
                rs.getBoolean("bloqueado"));
    }

    private List<Usuario> consultar(String sql, Object... parametros) {
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, parametros);
            try (ResultSet rs = ps.executeQuery()) {
                List<Usuario> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapear(rs));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    private void ejecutar(String sql, Object... parametros) {
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            asignar(ps, parametros);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    private static void asignar(PreparedStatement ps, Object... parametros) throws SQLException {
        for (int i = 0; i < parametros.length; i++) {
            ps.setObject(i + 1, parametros[i]);
        }
    }
}
