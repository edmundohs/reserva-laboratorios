package com.uni.reservalab.controller;

import com.uni.reservalab.dao.LaboratorioDAO;
import com.uni.reservalab.model.Laboratorio;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;

import java.util.List;

/**
 * Controlador de la vista principal. Comprueba la conexión a SQL Server
 * y lista los laboratorios activos.
 */
public class PrincipalController {

    @FXML private Label lblEstado;
    @FXML private ListView<Laboratorio> lstLaboratorios;
    @FXML private Button btnProbar;

    private final LaboratorioDAO dao = new LaboratorioDAO();

    @FXML
    private void onProbarConexion() {
        btnProbar.setDisable(true);
        lblEstado.setText("Conectando con SQL Server...");

        Thread hilo = new Thread(() -> {
            try {
                List<Laboratorio> labs = dao.listarActivos();
                Platform.runLater(() -> {
                    lstLaboratorios.getItems().setAll(labs);
                    lblEstado.setText("Conexión correcta. Laboratorios activos: " + labs.size());
                    btnProbar.setDisable(false);
                });
            } catch (Exception e) {
                Platform.runLater(() -> {
                    lblEstado.setText("Sin conexión: " + e.getMessage());
                    btnProbar.setDisable(false);
                });
            }
        }, "probar-conexion");
        hilo.setDaemon(true);
        hilo.start();
    }
}
