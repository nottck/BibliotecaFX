package cl.biblioteca.controller;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.stage.Window;

final class Dialogos {
    private Dialogos() {}

    static void error(Window ventana, String mensaje) {
        Alert alerta = crear(ventana, Alert.AlertType.ERROR, "No se pudo completar la operación", mensaje);
        alerta.showAndWait();
    }

    static boolean confirmar(Window ventana, String mensaje) {
        Alert alerta = crear(ventana, Alert.AlertType.CONFIRMATION, "Confirmar eliminación", mensaje);
        return alerta.showAndWait().filter(ButtonType.OK::equals).isPresent();
    }

    private static Alert crear(Window ventana, Alert.AlertType tipo, String titulo, String mensaje) {
        Alert alerta = new Alert(tipo);
        if (ventana != null) alerta.initOwner(ventana);
        alerta.setTitle("BibliotecaFX");
        alerta.setHeaderText(titulo);
        alerta.setContentText(mensaje);
        return alerta;
    }
}
