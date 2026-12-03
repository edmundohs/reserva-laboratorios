package com.uni.reservalab.controller;

import com.uni.reservalab.model.UsoHora;
import com.uni.reservalab.model.UsoLaboratorio;
import com.uni.reservalab.service.Contexto;
import com.uni.reservalab.ui.Formato;
import com.uni.reservalab.ui.Mensajes;
import com.uni.reservalab.ui.Tablas;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.*;
import java.time.LocalDate;
import java.util.List;

/** Reporte de reservas por laboratorio y por hora dentro de un periodo. */
public class ReportesController {
    @FXML private DatePicker dpDesde, dpHasta;
    @FXML private TableView<UsoLaboratorio> tblUso;
    @FXML private TableColumn<UsoLaboratorio, String> colLaboratorio, colAprobadas, colPendientes,
            colRechazadas, colCanceladas, colTotal, colOcupacion;
    @FXML private BarChart<String, Number> graficoHoras;

    @FXML private void initialize() {
        dpHasta.setValue(LocalDate.now());
        dpDesde.setValue(LocalDate.now().minusDays(29));
        Tablas.texto(colLaboratorio, u -> u.codigo() + " - " + u.nombre());
        Tablas.texto(colAprobadas, u -> Integer.toString(u.aprobadas()));
        Tablas.texto(colPendientes, u -> Integer.toString(u.pendientes()));
        Tablas.texto(colRechazadas, u -> Integer.toString(u.rechazadas()));
        Tablas.texto(colCanceladas, u -> Integer.toString(u.canceladas()));
        Tablas.texto(colTotal, u -> Integer.toString(u.total()));
        Tablas.texto(colOcupacion, u -> Formato.porcentaje(u.ocupacionPct()));
        generar();
    }

    @FXML private void generar() {
        LocalDate desde = dpDesde.getValue(), hasta = dpHasta.getValue();
        // No sustituir un reporte válido por datos parciales si una consulta falla.
        try {
            List<UsoLaboratorio> laboratorios = Contexto.reportes().usoPorLaboratorio(desde, hasta);
            List<UsoHora> horas = Contexto.reportes().usoPorHora(desde, hasta);
            tblUso.setItems(FXCollections.observableArrayList(laboratorios));
            XYChart.Series<String, Number> serie = new XYChart.Series<>();
            serie.setName("Reservas aprobadas");
            for (UsoHora h : horas) serie.getData().add(new XYChart.Data<>(String.format("%02d:00", h.hora()), h.aprobadas()));
            graficoHoras.getData().setAll(FXCollections.observableArrayList(serie));
        } catch (com.uni.reservalab.service.NegocioException e) {
            Mensajes.advertencia(e.getMessage());
        } catch (com.uni.reservalab.dao.DatosException e) {
            Mensajes.error("No se pudo generar el reporte.\n\n" + e.getMessage());
        }
    }
}
