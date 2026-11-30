package com.uni.reservalab.dao;

import com.uni.reservalab.model.Laboratorio;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Acceso a datos de Laboratorio. Usa PreparedStatement en todas las consultas. */
public class LaboratorioDAO {

    private static final String SELECT =
            "SELECT l.LaboratorioID, l.codigo, l.nombre, l.ubicacion, l.capacidad, l.EncargadoID, "
          + "u.nombres + ' ' + u.apellidos AS encargado, l.activo "
          + "FROM Laboratorio l JOIN Usuario u ON u.UsuarioID = l.EncargadoID ";

    public List<Laboratorio> listar(boolean soloActivos) {
        String sql = SELECT + (soloActivos ? "WHERE l.activo = 1 " : "") + "ORDER BY l.codigo";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            List<Laboratorio> lista = new ArrayList<>();
            while (rs.next()) {
                lista.add(mapear(rs));
            }
            return lista;
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    public Optional<Laboratorio> porId(int id) {
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(SELECT + "WHERE l.LaboratorioID = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    public void insertar(String codigo, String nombre, String ubicacion, int capacidad, int encargadoId) {
        String sql = "INSERT INTO Laboratorio (codigo, nombre, ubicacion, capacidad, EncargadoID) "
                + "VALUES (?, ?, ?, ?, ?)";
        ejecutar(sql, codigo, nombre, ubicacion, capacidad, encargadoId);
    }

    public void actualizar(int id, String codigo, String nombre, String ubicacion, int capacidad, int encargadoId) {
        String sql = "UPDATE Laboratorio SET codigo = ?, nombre = ?, ubicacion = ?, capacidad = ?, "
                + "EncargadoID = ? WHERE LaboratorioID = ?";
        ejecutar(sql, codigo, nombre, ubicacion, capacidad, encargadoId, id);
    }

    public void setActivo(int id, boolean activo) {
        ejecutar("UPDATE Laboratorio SET activo = ? WHERE LaboratorioID = ?", activo, id);
    }

    private static Laboratorio mapear(ResultSet rs) throws SQLException {
        return new Laboratorio(
                rs.getInt("LaboratorioID"),
                rs.getString("codigo"),
                rs.getString("nombre"),
                rs.getString("ubicacion"),
                rs.getInt("capacidad"),
                rs.getInt("EncargadoID"),
                rs.getString("encargado"),
                rs.getBoolean("activo"));
    }

    private void ejecutar(String sql, Object... parametros) {
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            for (int i = 0; i < parametros.length; i++) {
                ps.setObject(i + 1, parametros[i]);
            }
            ps.executeUpdate();
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }
}
