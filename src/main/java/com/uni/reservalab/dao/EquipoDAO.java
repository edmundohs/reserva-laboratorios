package com.uni.reservalab.dao;

import com.uni.reservalab.model.Equipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/** Acceso a datos de Equipo. Usa PreparedStatement en todas las consultas. */
public class EquipoDAO {

    public List<Equipo> listarPorLaboratorio(int laboratorioId) {
        String sql = "SELECT EquipoID, LaboratorioID, codigo, nombre, activo FROM Equipo "
                + "WHERE LaboratorioID = ? ORDER BY codigo";
        try (Connection cn = Conexion.obtener(); PreparedStatement ps = cn.prepareStatement(sql)) {
            ps.setInt(1, laboratorioId);
            try (ResultSet rs = ps.executeQuery()) {
                List<Equipo> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(new Equipo(rs.getInt("EquipoID"), rs.getInt("LaboratorioID"),
                            rs.getString("codigo"), rs.getString("nombre"), rs.getBoolean("activo")));
                }
                return lista;
            }
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }

    public void insertar(int laboratorioId, String codigo, String nombre) {
        ejecutar("INSERT INTO Equipo (LaboratorioID, codigo, nombre) VALUES (?, ?, ?)",
                laboratorioId, codigo, nombre);
    }

    public void actualizarNombre(int equipoId, String nombre) {
        ejecutar("UPDATE Equipo SET nombre = ? WHERE EquipoID = ?", nombre, equipoId);
    }

    public void setActivo(int equipoId, boolean activo) {
        ejecutar("UPDATE Equipo SET activo = ? WHERE EquipoID = ?", activo, equipoId);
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
