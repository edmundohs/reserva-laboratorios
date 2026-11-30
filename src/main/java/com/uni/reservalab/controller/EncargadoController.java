package com.uni.reservalab.controller;

import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.session.Sesion;
import com.uni.reservalab.ui.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

/** Pantalla del encargado de laboratorio. El trabajo está en SolicitudesController. */
public class EncargadoController {

    @FXML
    private Label lblUsuario;

    @FXML
    private void initialize() {
        Usuario usuario = Sesion.usuario();
        lblUsuario.setText(usuario.nombreCompleto() + "  (" + usuario.rol().etiqueta() + ")");
    }

    @FXML
    private void cerrarSesion() {
        Sesion.cerrar();
        Navegador.mostrarLogin();
    }
}
