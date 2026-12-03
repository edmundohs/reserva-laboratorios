package com.uni.reservalab.controller;

import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.session.Sesion;
import com.uni.reservalab.ui.Formato;
import com.uni.reservalab.ui.Mensajes;
import com.uni.reservalab.ui.Tablas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;

/** Crea cuentas y permite activar o desbloquear usuarios. */
public class UsuariosController {
    @FXML private TableView<Usuario> tblUsuarios;
    @FXML private TableColumn<Usuario, String> colNombre, colCorreo, colRol, colActivo, colBloqueado;
    @FXML private TextField txtNombres, txtApellidos, txtCorreo;
    @FXML private PasswordField txtClave;
    @FXML private ComboBox<Rol> cmbRol;
    @FXML private Button btnEstado, btnDesbloquear;

    @FXML private void initialize() {
        Tablas.texto(colNombre, Usuario::nombreCompleto);
        Tablas.texto(colCorreo, Usuario::correo);
        Tablas.texto(colRol, u -> u.rol().etiqueta());
        Tablas.texto(colActivo, u -> Formato.siNo(u.activo()));
        Tablas.texto(colBloqueado, u -> Formato.siNo(u.bloqueado()));
        cmbRol.setItems(FXCollections.observableArrayList(Rol.values()));
        tblUsuarios.getSelectionModel().selectedItemProperty().addListener((o, anterior, actual) -> botones(actual));
        actualizar();
    }

    @FXML public void actualizar() {
        tblUsuarios.setItems(FXCollections.observableArrayList(
                Mensajes.cargar(() -> Contexto.usuarios().listar(), List.of())));
        botones(null);
    }

    private void botones(Usuario u) {
        btnEstado.setDisable(u == null || (u.activo() && u.id() == Sesion.usuario().id()));
        btnDesbloquear.setDisable(u == null || !u.bloqueado());
        if (u != null) btnEstado.setText(u.activo() ? "Desactivar" : "Activar");
    }

    @FXML private void crear() {
        boolean ok = Mensajes.ejecutar(() -> Contexto.usuarios().crear(txtNombres.getText(), txtApellidos.getText(),
                txtCorreo.getText(), txtClave.getText(), cmbRol.getValue()));
        if (ok) {
            txtNombres.clear(); txtApellidos.clear(); txtCorreo.clear(); txtClave.clear();
            cmbRol.getSelectionModel().clearSelection(); actualizar();
        }
    }

    @FXML private void cambiarEstado() {
        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();
        if (u != null && Mensajes.confirmar("¿" + (u.activo() ? "Desactivar" : "Activar") + " a " + u.nombreCompleto() + "?")) {
            if (Mensajes.ejecutar(() -> Contexto.usuarios().setActivo(Sesion.usuario(), u.id(), !u.activo()))) actualizar();
        }
    }

    @FXML private void desbloquear() {
        Usuario u = tblUsuarios.getSelectionModel().getSelectedItem();
        if (u != null && Mensajes.confirmar("¿Desbloquear la cuenta de " + u.nombreCompleto() + "?")) {
            if (Mensajes.ejecutar(() -> Contexto.usuarios().desbloquear(u.id()))) actualizar();
        }
    }
}
