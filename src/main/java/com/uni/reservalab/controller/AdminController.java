package com.uni.reservalab.controller;

import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.session.Sesion;
import com.uni.reservalab.ui.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Pantalla principal de administración. */
public class AdminController {
    @FXML private Label lblUsuario;

    @FXML private void initialize() {
        Usuario usuario = Sesion.usuario();
        lblUsuario.setText(usuario.nombreCompleto() + "  (" + usuario.rol().etiqueta() + ")");
    }

    @FXML private void cerrarSesion() {
        Sesion.cerrar();
        Navegador.mostrarLogin();
    }
}
