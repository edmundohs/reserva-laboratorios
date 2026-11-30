package com.uni.reservalab.ui;

import com.uni.reservalab.dao.DatosException;
import com.uni.reservalab.service.NegocioException;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.TextInputDialog;

import java.util.Optional;
import java.util.function.Supplier;

/** Cuadros de diálogo y manejo uniforme de errores en la interfaz. */
public final class Mensajes {

    private Mensajes() {
    }

    /**
     * Ejecuta una acción mostrando al usuario cualquier error de negocio o de base de datos.
     *
     * @return true si la acción terminó sin errores
     */
    public static boolean ejecutar(Runnable accion) {
        try {
            accion.run();
            return true;
        } catch (NegocioException e) {
            advertencia(e.getMessage());
        } catch (DatosException e) {
            error("No se pudo completar la operación con la base de datos.\n\n" + e.getMessage());
        }
        return false;
    }

    /** Obtiene datos mostrando los errores; si falla devuelve el valor por defecto. */
    public static <T> T cargar(Supplier<T> consulta, T porDefecto) {
        try {
            return consulta.get();
        } catch (NegocioException e) {
            advertencia(e.getMessage());
        } catch (DatosException e) {
            error("No se pudo consultar la base de datos.\n\n" + e.getMessage());
        }
        return porDefecto;
    }

    public static void info(String mensaje) {
        mostrar(Alert.AlertType.INFORMATION, "Información", mensaje);
    }

    public static void advertencia(String mensaje) {
        mostrar(Alert.AlertType.WARNING, "Atención", mensaje);
    }

    public static void error(String mensaje) {
        mostrar(Alert.AlertType.ERROR, "Error", mensaje);
    }

    public static boolean confirmar(String mensaje) {
        Alert alerta = new Alert(Alert.AlertType.CONFIRMATION, mensaje, ButtonType.YES, ButtonType.NO);
        alerta.setTitle("Confirmar");
        alerta.setHeaderText(null);
        return alerta.showAndWait().filter(b -> b == ButtonType.YES).isPresent();
    }

    public static Optional<String> pedirTexto(String titulo, String mensaje) {
        TextInputDialog dialogo = new TextInputDialog();
        dialogo.setTitle(titulo);
        dialogo.setHeaderText(mensaje);
        dialogo.setContentText("Motivo:");
        return dialogo.showAndWait();
    }

    private static void mostrar(Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo, mensaje, ButtonType.OK);
        alerta.setTitle(titulo);
        alerta.setHeaderText(null);
        alerta.showAndWait();
    }
}
