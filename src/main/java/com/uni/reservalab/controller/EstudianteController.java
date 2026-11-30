package com.uni.reservalab.controller;

import com.uni.reservalab.model.EstadoHorario;
import com.uni.reservalab.model.EstadoReserva;
import com.uni.reservalab.model.Horario;
import com.uni.reservalab.model.Laboratorio;
import com.uni.reservalab.model.Reserva;
import com.uni.reservalab.model.Usuario;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.session.Sesion;
import com.uni.reservalab.ui.Formato;
import com.uni.reservalab.ui.Mensajes;
import com.uni.reservalab.ui.Navegador;
import com.uni.reservalab.ui.Tablas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DateCell;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;

import java.time.LocalDate;
import java.util.List;

/** Pantalla del estudiante: consultar disponibilidad (CU-01), solicitar (CU-02) y cancelar (CU-03). */
public class EstudianteController {

    @FXML
    private Label lblUsuario;
    @FXML
    private ComboBox<Laboratorio> cboLaboratorio;
    @FXML
    private DatePicker dpFecha;
    @FXML
    private TableView<Horario> tblHorarios;
    @FXML
    private TableColumn<Horario, String> colHora;
    @FXML
    private TableColumn<Horario, String> colEstado;
    @FXML
    private Button btnSolicitar;
    @FXML
    private TableView<Reserva> tblReservas;
    @FXML
    private TableColumn<Reserva, String> colRFecha;
    @FXML
    private TableColumn<Reserva, String> colRHora;
    @FXML
    private TableColumn<Reserva, String> colRLaboratorio;
    @FXML
    private TableColumn<Reserva, String> colREstado;
    @FXML
    private TableColumn<Reserva, String> colRMotivo;
    @FXML
    private Button btnCancelar;

    private Usuario usuario;

    @FXML
    private void initialize() {
        usuario = Sesion.usuario();
        lblUsuario.setText(usuario.nombreCompleto() + "  (" + usuario.rol().etiqueta() + ")");

        Tablas.texto(colHora, h -> Formato.rango(h.inicio(), h.fin()));
        Tablas.texto(colEstado, h -> h.estado().etiqueta());
        Tablas.colorearHorarios(tblHorarios);

        Tablas.texto(colRFecha, r -> Formato.fecha(r.fecha()));
        Tablas.texto(colRHora, Formato::rango);
        Tablas.texto(colRLaboratorio, r -> r.laboratorioCodigo() + " - " + r.laboratorioNombre());
        Tablas.texto(colREstado, r -> r.estado().etiqueta());
        Tablas.texto(colRMotivo, r -> r.motivoRechazo() == null ? "" : r.motivoRechazo());

        // No se pueden elegir días anteriores a hoy
        dpFecha.setDayCellFactory(selector -> new DateCell() {
            @Override
            public void updateItem(LocalDate dia, boolean vacio) {
                super.updateItem(dia, vacio);
                setDisable(!vacio && dia.isBefore(LocalDate.now()));
            }
        });
        dpFecha.setValue(LocalDate.now());

        List<Laboratorio> laboratorios = Mensajes.cargar(Contexto.catalogo()::laboratoriosActivos, List.of());
        cboLaboratorio.setItems(FXCollections.observableArrayList(laboratorios));
        if (!laboratorios.isEmpty()) {
            cboLaboratorio.getSelectionModel().selectFirst();
        }

        tblHorarios.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> actualizarBotones());
        tblReservas.getSelectionModel().selectedItemProperty()
                .addListener((obs, anterior, actual) -> actualizarBotones());

        consultar();
        actualizarReservas();
    }

    @FXML
    private void consultar() {
        Laboratorio lab = cboLaboratorio.getValue();
        LocalDate fecha = dpFecha.getValue();
        if (lab == null || fecha == null) {
            tblHorarios.getItems().clear();
            return;
        }
        List<Horario> horarios = Mensajes.cargar(
                () -> Contexto.reservas().horarios(lab.id(), fecha, usuario.id()), List.of());
        tblHorarios.setItems(FXCollections.observableArrayList(horarios));
        actualizarBotones();
    }

    @FXML
    private void solicitar() {
        Laboratorio lab = cboLaboratorio.getValue();
        LocalDate fecha = dpFecha.getValue();
        Horario horario = tblHorarios.getSelectionModel().getSelectedItem();
        if (lab == null || fecha == null || horario == null) {
            return;
        }
        String detalle = lab.codigo() + " el " + Formato.fecha(fecha) + " de "
                + Formato.rango(horario.inicio(), horario.fin());
        if (!Mensajes.confirmar("¿Solicitar la reserva de " + detalle + "?")) {
            return;
        }
        boolean ok = Mensajes.ejecutar(() -> Contexto.reservas().solicitar(usuario, lab.id(), fecha, horario.inicio()));
        if (ok) {
            Mensajes.info("Solicitud enviada. Quedó en estado Pendiente hasta que el encargado la apruebe.");
        }
        consultar();
        actualizarReservas();
    }

    @FXML
    private void actualizarReservas() {
        List<Reserva> reservas = Mensajes.cargar(() -> Contexto.reservas().misReservas(usuario), List.of());
        tblReservas.setItems(FXCollections.observableArrayList(reservas));
        actualizarBotones();
    }

    @FXML
    private void cancelar() {
        Reserva reserva = tblReservas.getSelectionModel().getSelectedItem();
        if (reserva == null) {
            return;
        }
        if (!Mensajes.confirmar("¿Cancelar tu reserva de " + reserva.laboratorioCodigo() + " el "
                + Formato.fecha(reserva.fecha()) + " a las " + Formato.hora(reserva.horaInicio()) + "?")) {
            return;
        }
        Mensajes.ejecutar(() -> Contexto.reservas().cancelar(usuario, reserva.id()));
        actualizarReservas();
        consultar();
    }

    @FXML
    private void cerrarSesion() {
        Sesion.cerrar();
        Navegador.mostrarLogin();
    }

    private void actualizarBotones() {
        Horario horario = tblHorarios.getSelectionModel().getSelectedItem();
        btnSolicitar.setDisable(horario == null || horario.estado() != EstadoHorario.LIBRE);

        Reserva reserva = tblReservas.getSelectionModel().getSelectedItem();
        boolean cancelable = reserva != null
                && (reserva.estado() == EstadoReserva.PENDIENTE || reserva.estado() == EstadoReserva.APROBADA);
        btnCancelar.setDisable(!cancelable);
    }
}
