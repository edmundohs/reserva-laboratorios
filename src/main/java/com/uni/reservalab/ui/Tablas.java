package com.uni.reservalab.ui;

import com.uni.reservalab.model.Horario;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableRow;
import javafx.scene.control.TableView;

import java.util.function.Function;

/** Utilidades para configurar las tablas sin repetir código. */
public final class Tablas {

    private static final String[] CLASES_HORARIO = {
            "fila-libre", "fila-ocupado", "fila-pendiente", "fila-propia", "fila-pasado"};

    private Tablas() {
    }

    /** Muestra en la columna el texto que devuelve la función para cada fila. */
    public static <S> void texto(TableColumn<S, String> columna, Function<S, String> valor) {
        columna.setCellValueFactory(celda -> new ReadOnlyStringWrapper(valor.apply(celda.getValue())));
    }

    /** Pinta cada fila según el estado del horario (libre, ocupado, etc.). */
    public static void colorearHorarios(TableView<Horario> tabla) {
        tabla.setRowFactory(t -> new TableRow<>() {
            @Override
            protected void updateItem(Horario horario, boolean vacio) {
                super.updateItem(horario, vacio);
                getStyleClass().removeAll(CLASES_HORARIO);
                if (!vacio && horario != null) {
                    getStyleClass().add(horario.estado().claseCss());
                }
            }
        });
    }
}
