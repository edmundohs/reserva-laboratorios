package com.uni.reservalab.service;

import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.UsoLaboratorio;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static com.uni.reservalab.service.Fakes.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Pruebas de las validaciones de CatalogoService, UsuarioService y ReporteService. */
class GestionServiceTest {

    private static String mensaje(Runnable accion) {
        return assertThrows(NegocioException.class, accion::run).getMessage();
    }

    // ---- CU-05 ----

    @Test
    void crearLaboratorioValidaLosCampos() {
        LaboratorioFake dao = new LaboratorioFake();
        CatalogoService catalogo = new CatalogoService(dao, new EquipoFake(), new UsuarioFake());

        assertTrue(mensaje(() -> catalogo.crearLaboratorio("", "Redes", "A", "20", ENCARGADO)).contains("código"));
        assertTrue(mensaje(() -> catalogo.crearLaboratorio("LAB-09", "Redes", "A", "abc", ENCARGADO)).contains("número"));
        assertTrue(mensaje(() -> catalogo.crearLaboratorio("LAB-09", "Redes", "A", "0", ENCARGADO)).contains("entre 1 y 255"));
        assertTrue(mensaje(() -> catalogo.crearLaboratorio("LAB-09", "Redes", "A", "300", ENCARGADO)).contains("entre 1 y 255"));
        assertTrue(mensaje(() -> catalogo.crearLaboratorio("LAB-09", "Redes", "A", "20", null)).contains("encargado"));
        assertTrue(mensaje(() -> catalogo.crearLaboratorio("CODIGO-MUY-LARGO", "Redes", "A", "20", ENCARGADO))
                .contains("10 caracteres"));
        assertTrue(dao.insertados.isEmpty());

        catalogo.crearLaboratorio(" LAB-09 ", "Redes", "  ", "20", ENCARGADO);
        assertEquals("LAB-09|Redes|null|20|10", dao.insertados.get(0));
    }

    @Test
    void unCodigoDeLaboratorioRepetidoSeExplicaAlUsuario() {
        LaboratorioFake dao = new LaboratorioFake();
        dao.duplicado = true;
        CatalogoService catalogo = new CatalogoService(dao, new EquipoFake(), new UsuarioFake());
        assertTrue(mensaje(() -> catalogo.crearLaboratorio("LAB-01", "Redes", "A", "20", ENCARGADO))
                .contains("Ya existe un laboratorio"));
    }

    // ---- usuarios ----

    @Test
    void crearUsuarioExigeCorreoInstitucionalYClaveLarga() {
        UsuarioFake dao = new UsuarioFake();
        UsuarioService servicio = new UsuarioService(dao);

        assertTrue(mensaje(() -> servicio.crear("Ana", "Perez", "ana@gmail.com", "Clave1234", Rol.ESTUDIANTE))
                .contains("@uni.pe"));
        assertTrue(mensaje(() -> servicio.crear("Ana", "Perez", "ana@uni.pe", "corta", Rol.ESTUDIANTE))
                .contains("8 caracteres"));
        assertTrue(mensaje(() -> servicio.crear("", "Perez", "ana@uni.pe", "Clave1234", Rol.ESTUDIANTE))
                .contains("obligatorio"));
        assertTrue(mensaje(() -> servicio.crear("Ana", "Perez", "ana@uni.pe", "Clave1234", null)).contains("rol"));
    }

    @Test
    void elDominioDelCorreoDependeDelRol() {
        UsuarioFake dao = new UsuarioFake();
        UsuarioService servicio = new UsuarioService(dao);

        // estudiantes: solo @uni.pe
        assertTrue(mensaje(() -> servicio.crear("Ana", "Perez", "ana@uni.edu.pe", "Clave1234", Rol.ESTUDIANTE))
                .contains("@uni.pe"));
        // encargados y administradores: solo @uni.edu.pe
        assertTrue(mensaje(() -> servicio.crear("Elena", "Soto", "elena@uni.pe", "Clave1234", Rol.ENCARGADO))
                .contains("@uni.edu.pe"));
        assertTrue(mensaje(() -> servicio.crear("Admin", "Demo", "admin@uni.pe", "Clave1234", Rol.ADMINISTRADOR))
                .contains("@uni.edu.pe"));
        assertTrue(mensaje(() -> servicio.crear("Elena", "Soto", "elena@gmail.com", "Clave1234", Rol.ENCARGADO))
                .contains("@uni.edu.pe"));
        assertTrue(dao.ultimoHashInsertado == null);

        servicio.crear("Ana", "Perez", "ana@uni.pe", "Clave1234", Rol.ESTUDIANTE);
        servicio.crear("Elena", "Soto", "Elena@UNI.EDU.PE", "Clave1234", Rol.ENCARGADO);
        servicio.crear("Admin", "Demo", "admin@uni.edu.pe", "Clave1234", Rol.ADMINISTRADOR);
        assertTrue(dao.ultimoHashInsertado != null);
    }

    @Test
    void laContrasenaSeGuardaCifrada() {
        UsuarioFake dao = new UsuarioFake();
        new UsuarioService(dao).crear("Ana", "Perez", "ANA@uni.pe", "Clave1234", Rol.ESTUDIANTE);
        assertNotEquals("Clave1234", dao.ultimoHashInsertado);
        assertTrue(PasswordHasher.verificar("Clave1234", dao.ultimoHashInsertado));
    }

    @Test
    void unCorreoRepetidoSeExplicaAlUsuario() {
        UsuarioFake dao = new UsuarioFake();
        dao.duplicado = true;
        assertTrue(mensaje(() -> new UsuarioService(dao).crear("Ana", "Perez", "ana@uni.pe", "Clave1234", Rol.ESTUDIANTE))
                .contains("Ya existe un usuario"));
    }

    @Test
    void nadiePuedeDesactivarSuPropiaCuenta() {
        UsuarioFake dao = new UsuarioFake();
        UsuarioService servicio = new UsuarioService(dao);
        assertTrue(mensaje(() -> servicio.setActivo(ADMIN, ADMIN.id(), false)).contains("propia cuenta"));
        assertTrue(dao.cambios.isEmpty());
        servicio.setActivo(ADMIN, ESTUDIANTE.id(), false);
        assertEquals("activo 1=false", dao.cambios.get(0));
    }

    // ---- CU-06 ----

    @Test
    void laOcupacionEsElPorcentajeDeBloquesAprobadosDelPeriodo() {
        ReservaFake dao = new ReservaFake();
        dao.uso.add(new UsoLaboratorio("LAB-01", "Circuitos", 15, 2, 1, 0, 18, 0));
        ReporteService reporte = new ReporteService(dao);

        // 1 día = 15 bloques disponibles (7:00 a 22:00); 15 aprobadas = 100 %
        List<UsoLaboratorio> uno = reporte.usoPorLaboratorio(HOY, HOY);
        assertEquals(100.0, uno.get(0).ocupacionPct(), 0.001);

        // 10 días = 150 bloques; 15 aprobadas = 10 %
        List<UsoLaboratorio> diez = reporte.usoPorLaboratorio(HOY, HOY.plusDays(9));
        assertEquals(10.0, diez.get(0).ocupacionPct(), 0.001);
    }

    @Test
    void elReporteValidaElPeriodo() {
        ReporteService reporte = new ReporteService(new ReservaFake());
        assertTrue(mensaje(() -> reporte.usoPorLaboratorio(null, HOY)).contains("fechas"));
        assertTrue(mensaje(() -> reporte.usoPorLaboratorio(HOY, HOY.minusDays(1))).contains("anterior"));
        assertTrue(mensaje(() -> reporte.usoPorHora(HOY, LocalDate.of(2028, 1, 1))).contains("un año"));
        assertEquals(1, reporte.usoPorHora(HOY, HOY).size());
    }
}
