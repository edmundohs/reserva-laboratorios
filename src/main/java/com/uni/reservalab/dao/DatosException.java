package com.uni.reservalab.dao;

import java.sql.SQLException;

/** Error al acceder a la base de datos. Envuelve las excepciones de JDBC. */
public class DatosException extends RuntimeException {

    private static final int ERROR_RESTRICCION_UNICA = 2627;
    private static final int ERROR_INDICE_UNICO = 2601;

    private final boolean duplicado;

    public DatosException(String mensaje, Throwable causa) {
        this(mensaje, causa, false);
    }

    public DatosException(String mensaje, Throwable causa, boolean duplicado) {
        super(mensaje, causa);
        this.duplicado = duplicado;
    }

    /** Indica que falló una restricción de unicidad (clave o índice único). */
    public boolean esDuplicado() {
        return duplicado;
    }

    public static DatosException de(SQLException e) {
        int codigo = e.getErrorCode();
        boolean dup = codigo == ERROR_RESTRICCION_UNICA || codigo == ERROR_INDICE_UNICO;
        return new DatosException("Error de base de datos: " + e.getMessage(), e, dup);
    }
}
