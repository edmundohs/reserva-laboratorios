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
 * Se copia a partir de db.properties.example.
 */
public final class Conexion {

    public static final String ARCHIVO = "db.properties";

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

    /** Abre una conexión usando db.properties del directorio de trabajo. */
    public static Connection obtener() throws SQLException, IOException {
        Properties p = cargarConfiguracion(Path.of(ARCHIVO));
        return DriverManager.getConnection(
                p.getProperty("db.url"),
                p.getProperty("db.user"),
                p.getProperty("db.password"));
    }
}
