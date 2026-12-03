package com.uni.reservalab.controller;

import com.uni.reservalab.model.Equipo;
import com.uni.reservalab.model.Laboratorio;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.ui.Formato;
import com.uni.reservalab.ui.Mensajes;
import com.uni.reservalab.ui.Tablas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import java.util.List;

/** Equipos de un laboratorio: alta, cambio de nombre y activación. */
public class EquiposController {
    @FXML private ComboBox<Laboratorio> cmbLaboratorio;
    @FXML private TableView<Equipo> tblEquipos;
    @FXML private TableColumn<Equipo, String> colCodigo, colNombre, colActivo;
    @FXML private TextField txtCodigo, txtNombre;
    @FXML private Button btnGuardar, btnEstado;

    @FXML private void initialize() {
        Tablas.texto(colCodigo, Equipo::codigo);
        Tablas.texto(colNombre, Equipo::nombre);
        Tablas.texto(colActivo, e -> Formato.siNo(e.activo()));
        cmbLaboratorio.valueProperty().addListener((o, anterior, actual) -> { nuevo(); cargarEquipos(); });
        tblEquipos.getSelectionModel().selectedItemProperty().addListener((o, anterior, actual) -> seleccionar(actual));
        actualizar();
    }

    @FXML public void actualizar() {
        Laboratorio seleccionado = cmbLaboratorio.getValue();
        cmbLaboratorio.setItems(FXCollections.observableArrayList(
                Mensajes.cargar(() -> Contexto.catalogo().laboratorios(), List.of())));
        if (seleccionado != null) cmbLaboratorio.getItems().stream().filter(l -> l.id() == seleccionado.id())
                .findFirst().ifPresent(cmbLaboratorio.getSelectionModel()::select);
        cargarEquipos();
    }

    private void cargarEquipos() {
        Laboratorio l = cmbLaboratorio.getValue();
        tblEquipos.setItems(FXCollections.observableArrayList(l == null ? List.of() :
                Mensajes.cargar(() -> Contexto.catalogo().equipos(l.id()), List.of())));
    }

    private void seleccionar(Equipo e) {
        if (e == null) {
            txtCodigo.setDisable(false);
            btnGuardar.setText("Crear equipo");
            btnEstado.setDisable(true);
            return;
        }
        txtCodigo.setText(e.codigo());
        txtCodigo.setDisable(true);
        txtNombre.setText(e.nombre());
        btnGuardar.setText("Guardar nombre");
        btnEstado.setText(e.activo() ? "Desactivar" : "Activar");
        btnEstado.setDisable(false);
    }

    @FXML private void nuevo() {
        tblEquipos.getSelectionModel().clearSelection();
        txtCodigo.clear(); txtNombre.clear();
        txtCodigo.setDisable(false);
        btnGuardar.setText("Crear equipo");
        btnEstado.setDisable(true);
    }

    @FXML private void guardar() {
        Equipo e = tblEquipos.getSelectionModel().getSelectedItem();
        boolean ok = Mensajes.ejecutar(() -> {
            if (e == null) Contexto.catalogo().crearEquipo(cmbLaboratorio.getValue(), txtCodigo.getText(), txtNombre.getText());
            else Contexto.catalogo().actualizarEquipo(e.id(), txtNombre.getText());
        });
        if (ok) { cargarEquipos(); nuevo(); }
    }

    @FXML private void cambiarEstado() {
        Equipo e = tblEquipos.getSelectionModel().getSelectedItem();
        if (e != null && Mensajes.confirmar("¿" + (e.activo() ? "Desactivar" : "Activar") + " el equipo " + e.codigo() + "?")) {
            if (Mensajes.ejecutar(() -> Contexto.catalogo().setEquipoActivo(e.id(), !e.activo()))) cargarEquipos();
        }
    }
}
