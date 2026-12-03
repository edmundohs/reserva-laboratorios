package com.uni.reservalab.ui;

import com.uni.reservalab.model.Usuario;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

/** Cambia entre las pantallas de la aplicación. */
public final class Navegador {

    private static final String RUTA_VISTAS = "/com/uni/reservalab/view/";
    private static final String TITULO = "Reserva de Laboratorios y Equipos - UNI FIEE";

    private static Stage escenario;

    private Navegador() {
    }

    public static void iniciar(Stage stage) {
        escenario = stage;
        escenario.setTitle(TITULO);
        mostrarLogin();
        escenario.show();
    }

    public static void mostrarLogin() {
        mostrar("login", 480, 560);
        escenario.setMinWidth(0);
        escenario.setMinHeight(0);
    }

    /** Abre la pantalla que corresponde al rol del usuario. */
    public static void mostrarPrincipal(Usuario usuario) {
        String vista = switch (usuario.rol()) {
            case ESTUDIANTE -> "estudiante";
            case ENCARGADO -> "encargado";
            case ADMINISTRADOR -> "admin";
        };
        mostrar(vista, 1100, 700);
        escenario.setMinWidth(900);
        escenario.setMinHeight(600);
    }

    private static void mostrar(String vista, double ancho, double alto) {
        Parent raiz = cargar(vista);
        Scene escena = new Scene(raiz, ancho, alto);
        URL css = Navegador.class.getResource(RUTA_VISTAS + "app.css");
        if (css != null) {
            escena.getStylesheets().add(css.toExternalForm());
        }
        escenario.setScene(escena);
        escenario.sizeToScene();
        escenario.centerOnScreen();
    }

    private static Parent cargar(String vista) {
        URL fxml = Navegador.class.getResource(RUTA_VISTAS + vista + ".fxml");
        if (fxml == null) {
            throw new IllegalStateException("No se encontró la vista " + vista + ".fxml");
        }
        try {
            return FXMLLoader.load(fxml);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo cargar la vista " + vista, e);
        }
    }
}
