package com.uni.reservalab.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Obtiene conexiones a SQL Server por JDBC (mssql-jdbc).
 * Los datos de conexión se leen del archivo local db.properties, que NO se versiona.
 * Se copia a partir de db.properties.example. Con -Dreservalab.config=ruta se puede usar otro archivo.
 */
public final class Conexion {

    public static final String ARCHIVO = "db.properties";
    private static final int SEGUNDOS_ESPERA = 5;

    private Conexion() {
    }

    /** Lee la configuración local. Lanza IOException si falta el archivo. */
    public static Properties cargarConfiguracion(Path archivo) throws IOException {
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(archivo)) {
            props.load(in);
        }
        return props;
    }

    /** Abre una conexión usando db.properties. */
    public static Connection obtener() {
        Path archivo = Path.of(System.getProperty("reservalab.config", ARCHIVO));
        try {
            Properties p = cargarConfiguracion(archivo);
            DriverManager.setLoginTimeout(SEGUNDOS_ESPERA);
            return DriverManager.getConnection(
                    p.getProperty("db.url"),
                    p.getProperty("db.user"),
                    p.getProperty("db.password"));
        } catch (IOException e) {
            throw new DatosException("No se encontró el archivo " + archivo.toAbsolutePath()
                    + ". Copia db.properties.example como db.properties y completa tus datos.", e);
        } catch (SQLException e) {
            throw DatosException.de(e);
        }
    }
}
