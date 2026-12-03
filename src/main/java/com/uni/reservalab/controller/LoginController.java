package com.uni.reservalab.controller;

import com.uni.reservalab.dao.DatosException;
import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.service.NegocioException;
import com.uni.reservalab.session.Sesion;
import com.uni.reservalab.ui.Navegador;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/** Pantalla de inicio de sesión (RF-01). */
public class LoginController {

    @FXML
    private TextField txtCorreo;
    @FXML
    private PasswordField txtClave;
    @FXML
    private Label lblError;
    @FXML
    private Button btnIngresar;

    @FXML
    private void initialize() {
        lblError.setText("");
    }

    @FXML
    private void ingresar() {
        lblError.setText("");
        btnIngresar.setDisable(true);
        try {
            Usuario usuario = Contexto.auth().iniciarSesion(txtCorreo.getText(), txtClave.getText());
            Sesion.iniciar(usuario);
            Navegador.mostrarPrincipal(usuario);
        } catch (NegocioException e) {
            lblError.setText(e.getMessage());
            txtClave.clear();
            txtClave.requestFocus();
        } catch (DatosException e) {
            lblError.setText("No se pudo conectar con la base de datos. " + e.getMessage());
        } finally {
            btnIngresar.setDisable(false);
        }
    }
}
