package com.uni.reservalab.controller;

import com.uni.reservalab.model.Laboratorio;
import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.ui.Formato;
import com.uni.reservalab.ui.Mensajes;
import com.uni.reservalab.ui.Tablas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;

/** Alta, edición y activación de laboratorios. */
public class LaboratoriosController {
    @FXML private TableView<Laboratorio> tblLaboratorios;
    @FXML private TableColumn<Laboratorio, String> colCodigo, colNombre, colUbicacion, colCapacidad, colEncargado, colActivo;
    @FXML private TextField txtCodigo, txtNombre, txtUbicacion, txtCapacidad;
    @FXML private ComboBox<Usuario> cmbEncargado;
    @FXML private Button btnGuardar, btnEstado;

    @FXML private void initialize() {
        Tablas.texto(colCodigo, Laboratorio::codigo);
        Tablas.texto(colNombre, Laboratorio::nombre);
        Tablas.texto(colUbicacion, l -> l.ubicacion() == null ? "" : l.ubicacion());
        Tablas.texto(colCapacidad, l -> Integer.toString(l.capacidad()));
        Tablas.texto(colEncargado, Laboratorio::encargadoNombre);
        Tablas.texto(colActivo, l -> Formato.siNo(l.activo()));
        tblLaboratorios.getSelectionModel().selectedItemProperty().addListener((o, anterior, actual) -> seleccionar(actual));
        actualizar();
    }

    @FXML public void actualizar() {
        Laboratorio seleccionado = tblLaboratorios.getSelectionModel().getSelectedItem();
        tblLaboratorios.setItems(FXCollections.observableArrayList(
                Mensajes.cargar(() -> Contexto.catalogo().laboratorios(), List.of())));
        cmbEncargado.setItems(FXCollections.observableArrayList(
                Mensajes.cargar(() -> Contexto.catalogo().encargadosDisponibles(), List.of())));
        if (seleccionado != null) tblLaboratorios.getItems().stream().filter(l -> l.id() == seleccionado.id())
                .findFirst().ifPresent(tblLaboratorios.getSelectionModel()::select);
    }

    private void seleccionar(Laboratorio l) {
        if (l == null) {
            btnGuardar.setText("Crear laboratorio");
            btnEstado.setDisable(true);
            return;
        }
        txtCodigo.setText(l.codigo());
        txtNombre.setText(l.nombre());
        txtUbicacion.setText(l.ubicacion() == null ? "" : l.ubicacion());
        txtCapacidad.setText(Integer.toString(l.capacidad()));
        cmbEncargado.getItems().stream().filter(u -> u.id() == l.encargadoId()).findFirst()
                .ifPresent(cmbEncargado.getSelectionModel()::select);
        btnGuardar.setText("Guardar cambios");
        btnEstado.setText(l.activo() ? "Desactivar" : "Activar");
        btnEstado.setDisable(false);
    }

    @FXML private void nuevo() {
        tblLaboratorios.getSelectionModel().clearSelection();
        txtCodigo.clear(); txtNombre.clear(); txtUbicacion.clear(); txtCapacidad.clear();
        cmbEncargado.getSelectionModel().clearSelection();
        btnGuardar.setText("Crear laboratorio");
        btnEstado.setDisable(true);
    }

    @FXML private void guardar() {
        Laboratorio l = tblLaboratorios.getSelectionModel().getSelectedItem();
        boolean ok = Mensajes.ejecutar(() -> {
            if (l == null) Contexto.catalogo().crearLaboratorio(txtCodigo.getText(), txtNombre.getText(),
                    txtUbicacion.getText(), txtCapacidad.getText(), cmbEncargado.getValue());
            else Contexto.catalogo().actualizarLaboratorio(l.id(), txtCodigo.getText(), txtNombre.getText(),
                    txtUbicacion.getText(), txtCapacidad.getText(), cmbEncargado.getValue());
        });
        if (ok) { actualizar(); nuevo(); }
    }

    @FXML private void cambiarEstado() {
        Laboratorio l = tblLaboratorios.getSelectionModel().getSelectedItem();
        if (l != null && Mensajes.confirmar("¿" + (l.activo() ? "Desactivar" : "Activar") + " el laboratorio " + l.codigo() + "?")) {
            if (Mensajes.ejecutar(() -> Contexto.catalogo().setLaboratorioActivo(l.id(), !l.activo()))) actualizar();
        }
    }
}
