package com.uni.reservalab.dao;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ConexionTest {

    @Test
    void cargaLaConfiguracionDesdeUnArchivo(@TempDir Path dir) throws IOException {
        Path archivo = dir.resolve("db.properties");
        Files.writeString(archivo, "db.url=jdbc:sqlserver://localhost\ndb.user=sa\ndb.password=x\n");

        Properties p = Conexion.cargarConfiguracion(archivo);

        assertEquals("jdbc:sqlserver://localhost", p.getProperty("db.url"));
        assertEquals("sa", p.getProperty("db.user"));
    }

    @Test
    void fallaSiNoExisteElArchivo(@TempDir Path dir) {
        assertThrows(IOException.class, () -> Conexion.cargarConfiguracion(dir.resolve("no-existe.properties")));
    }
}
