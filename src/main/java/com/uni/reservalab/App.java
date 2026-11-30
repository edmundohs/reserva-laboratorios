package com.uni.reservalab;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

/**
 * Punto de entrada de la aplicación JavaFX.
 * Carga la vista principal (FXML) y delega los eventos en su controlador (patrón MVC).
 */
public class App extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader loader = new FXMLLoader(App.class.getResource("view/principal.fxml"));
        Scene scene = new Scene(loader.load(), 640, 400);
        stage.setTitle("Reserva de Laboratorios y Equipos - FIEE UNI");
        stage.setScene(scene);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
