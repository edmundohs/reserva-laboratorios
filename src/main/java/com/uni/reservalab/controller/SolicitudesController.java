package com.uni.reservalab.controller;

import com.uni.reservalab.model.Reserva;
import com.uni.reservalab.model.Rol;
import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.session.Sesion;
import com.uni.reservalab.ui.Formato;
import com.uni.reservalab.ui.Mensajes;
import com.uni.reservalab.ui.Tablas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.util.List;
import java.util.Optional;

/** Solicitudes pendientes y su historial: aprobar o rechazar con motivo (CU-04, CU-09). */
public class SolicitudesController {

    @FXML
    private Label lblAlcance;
    @FXML
    private TableView<Reserva> tblPendientes;
    @FXML
    private TableColumn<Reserva, String> colPEstudiante;
    @FXML
    private TableColumn<Reserva, String> colPLaboratorio;
    @FXML
    private TableColumn<Reserva, String> colPFecha;
    @FXML
    private TableColumn<Reserva, String> colPHora;
    @FXML
    private Button btnAprobar;
    @FXML
    private Button btnRechazar;
    @FXML
    private TableView<Reserva> tblAtendidas;
    @FXML
    private TableColumn<Reserva, String> colAEstudiante;
    @FXML
    private TableColumn<Reserva, String> colALaboratorio;
    @FXML
    private TableColumn<Reserva, String> colAFecha;
    @FXML
    private TableColumn<Reserva, String> colAHora;
    @FXML
    private TableColumn<Reserva, String> colAEstado;
    @FXML
    private TableColumn<Reserva, String> colAMotivo;

    private Usuario usuario;

    @FXML
    private void initialize() {
        usuario = Sesion.usuario();
        lblAlcance.setText(usuario.rol() == Rol.ADMINISTRADOR
                ? "Mostrando las solicitudes de todos los laboratorios."
                : "Mostrando las solicitudes de los laboratorios que tienes a cargo.");

        Tablas.texto(colPEstudiante, Reserva::estudianteNombre);
        Tablas.texto(colPLaboratorio, r -> r.laboratorioCodigo() + " - " + r.laboratorioNombre());
        Tablas.texto(colPFecha, r -> Formato.fecha(r.fecha()));
        Tablas.texto(colPHora, Formato::rango);

        Tablas.texto(colAEstudiante, Reserva::estudianteNombre);
        Tablas.texto(colALaboratorio, r -> r.laboratorioCodigo() + " - " + r.laboratorioNombre());
        Tablas.texto(colAFecha, r -> Formato.fecha(r.fecha()));
        Tablas.texto(colAHora, Formato::rango);
        Tablas.texto(colAEstado, r -> r.estado().etiqueta());
        Tablas.texto(colAMotivo, r -> r.motivoRechazo() == null ? "" : r.motivoRechazo());

        tblPendientes.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> actualizarBotones());
        actualizar();
    }

    /** Vuelve a leer las solicitudes de la base de datos. */
    @FXML
    public void actualizar() {
        List<Reserva> pendientes = Mensajes.cargar(() -> Contexto.reservas().pendientes(usuario), List.of());
        List<Reserva> atendidas = Mensajes.cargar(() -> Contexto.reservas().atendidas(usuario), List.of());
        tblPendientes.setItems(FXCollections.observableArrayList(pendientes));
        tblAtendidas.setItems(FXCollections.observableArrayList(atendidas));
        actualizarBotones();
    }

    @FXML
    private void aprobar() {
        Reserva r = tblPendientes.getSelectionModel().getSelectedItem();
        if (r == null) {
            return;
        }
        if (!Mensajes.confirmar("¿Aprobar la solicitud de " + r.estudianteNombre() + " para " + r.laboratorioCodigo()
                + " el " + Formato.fecha(r.fecha()) + " (" + Formato.rango(r) + ")?\n\n"
                + "Si hay otras solicitudes para el mismo horario, serán rechazadas automáticamente.")) {
            return;
        }
        if (Mensajes.ejecutar(() -> Contexto.reservas().aprobar(usuario, r.id()))) {
            Mensajes.info("Solicitud aprobada. El horario quedó bloqueado.");
        }
        actualizar();
    }

    @FXML
    private void rechazar() {
        Reserva r = tblPendientes.getSelectionModel().getSelectedItem();
        if (r == null) {
            return;
        }
        Optional<String> motivo = Mensajes.pedirTexto("Rechazar solicitud",
                "Indica el motivo del rechazo para " + r.estudianteNombre() + " (" + r.laboratorioCodigo() + ", "
                        + Formato.fecha(r.fecha()) + " " + Formato.rango(r) + ")");
        if (motivo.isEmpty()) {
            return;
        }
        Mensajes.ejecutar(() -> Contexto.reservas().rechazar(usuario, r.id(), motivo.get()));
        actualizar();
    }

    private void actualizarBotones() {
        boolean sinSeleccion = tblPendientes.getSelectionModel().getSelectedItem() == null;
        btnAprobar.setDisable(sinSeleccion);
        btnRechazar.setDisable(sinSeleccion);
    }
}
