package com.uni.reservalab.dao;

import com.uni.reservalab.model.Laboratorio;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Acceso a datos de Laboratorio. Usa PreparedStatement en todas las consultas.
 */
public class LaboratorioDAO {

    private static final String SQL_ACTIVOS =
            "SELECT LaboratorioID, codigo, nombre, ubicacion, capacidad "
          + "FROM Laboratorio WHERE activo = ? ORDER BY codigo";

    public List<Laboratorio> listarActivos() throws SQLException, IOException {
        List<Laboratorio> lista = new ArrayList<>();
        try (Connection cn = Conexion.obtener();
             PreparedStatement ps = cn.prepareStatement(SQL_ACTIVOS)) {
            ps.setBoolean(1, true);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Laboratorio(
                            rs.getInt("LaboratorioID"),
                            rs.getString("codigo"),
                            rs.getString("nombre"),
                            rs.getString("ubicacion"),
                            rs.getInt("capacidad")));
                }
            }
        }
        return lista;
    }
}
