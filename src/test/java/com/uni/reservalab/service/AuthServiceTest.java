package com.uni.reservalab.service;

import com.uni.reservalab.model.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static com.uni.reservalab.service.Fakes.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AuthServiceTest {

    private UsuarioFake usuarios;
    private AuthService auth;

    @BeforeEach
    void preparar() {
        usuarios = new UsuarioFake();
        auth = new AuthService(usuarios);
    }

    private String mensaje(String correo, String clave) {
        return assertThrows(NegocioException.class, () -> auth.iniciarSesion(correo, clave)).getMessage();
    }

    @Test
    void conCredencialesCorrectasDevuelveElUsuario() {
        usuarios.agregar(ESTUDIANTE, "Clave1234", 0);
        Usuario u = auth.iniciarSesion("  ANA@uni.pe ", "Clave1234");
        assertEquals(ESTUDIANTE.id(), u.id());
        assertEquals(0, usuarios.reinicios);
    }

    @Test
    void unInicioCorrectoReiniciaLosIntentosFallidos() {
        usuarios.agregar(ESTUDIANTE, "Clave1234", 2);
        auth.iniciarSesion("ana@uni.pe", "Clave1234");
        assertEquals(1, usuarios.reinicios);
    }

    @Test
    void sinCorreoOClaveNoConsultaNada() {
        assertTrue(mensaje("", "x").contains("Ingresa"));
        assertTrue(mensaje("ana@uni.pe", "").contains("Ingresa"));
        assertTrue(mensaje(null, null).contains("Ingresa"));
    }

    @Test
    void correoInexistenteUsaElMismoMensajeQueClaveIncorrecta() {
        usuarios.agregar(ESTUDIANTE, "Clave1234", 0);
        String inexistente = mensaje("nadie@uni.pe", "Clave1234");
        String malaClave = mensaje("ana@uni.pe", "otra");
        assertTrue(inexistente.startsWith("Correo o contraseña incorrectos"));
        assertTrue(malaClave.startsWith("Correo o contraseña incorrectos"));
    }

    @Test
    void claveIncorrectaRegistraElFalloEIndicaLosIntentosRestantes() {
        usuarios.agregar(ESTUDIANTE, "Clave1234", 0);
        assertTrue(mensaje("ana@uni.pe", "mala").endsWith("Intentos restantes: 2."));
        assertEquals(1, usuarios.fallosRegistrados);
    }

    @Test
    void elTercerFalloBloqueaLaCuenta() {
        usuarios.agregar(ESTUDIANTE, "Clave1234", 2);
        assertTrue(mensaje("ana@uni.pe", "mala").contains("bloqueada"));
        assertEquals(1, usuarios.fallosRegistrados);
    }

    @Test
    void unaCuentaBloqueadaNoEntraNiConLaClaveCorrecta() {
        Usuario bloqueado = new Usuario(1, "Ana", "Perez", "ana@uni.pe", ESTUDIANTE.rol(), true, true);
        usuarios.agregar(bloqueado, "Clave1234", 3);
        assertTrue(mensaje("ana@uni.pe", "Clave1234").contains("bloqueada"));
        assertEquals(0, usuarios.fallosRegistrados);
    }

    @Test
    void unaCuentaDesactivadaNoEntra() {
        Usuario inactivo = new Usuario(1, "Ana", "Perez", "ana@uni.pe", ESTUDIANTE.rol(), false, false);
        usuarios.agregar(inactivo, "Clave1234", 0);
        assertTrue(mensaje("ana@uni.pe", "Clave1234").contains("desactivada"));
    }

    @Test
    void lasContrasenasSeCifranYSeVerifican() {
        String hash = PasswordHasher.hash("Clave1234");
        assertNotEquals("Clave1234", hash);
        assertTrue(hash.startsWith("$2a$"));
        assertTrue(PasswordHasher.verificar("Clave1234", hash));
        assertTrue(!PasswordHasher.verificar("clave1234", hash));
        assertTrue(!PasswordHasher.verificar("Clave1234", "esto-no-es-un-hash"));
        assertTrue(!PasswordHasher.verificar(null, hash));
        assertNotEquals(hash, PasswordHasher.hash("Clave1234")); // cada hash lleva su propia sal
    }
}
