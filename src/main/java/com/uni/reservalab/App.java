package com.uni.reservalab;

import com.uni.reservalab.ui.Navegador;
import javafx.application.Application;
import javafx.stage.Stage;

/** Punto de entrada de la aplicación de escritorio. */
public class App extends Application {

    @Override
    public void start(Stage stage) {
        Navegador.iniciar(stage);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
