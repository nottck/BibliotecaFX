package cl.biblioteca.app;

import cl.biblioteca.controller.MainController;
import cl.biblioteca.dao.BaseDatos;
import cl.biblioteca.dao.CategoriaDaoSqlite;
import cl.biblioteca.dao.DataAccessException;
import cl.biblioteca.dao.RecursoDaoSqlite;
import cl.biblioteca.model.Categoria;
import cl.biblioteca.model.Recurso;
import cl.biblioteca.repository.Repository;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

import java.io.IOException;
import java.nio.file.Path;

public class MainApp extends Application {
    @Override
    public void start(Stage stage) {
        try {
            BaseDatos bd = new BaseDatos(Path.of(System.getProperty("biblioteca.db", "data/biblioteca.db")));
            bd.inicializar();
            Repository<Recurso> recursos = new Repository<>(new RecursoDaoSqlite(bd));
            Repository<Categoria> categorias = new Repository<>(new CategoriaDaoSqlite(bd));
            FXMLLoader loader = new FXMLLoader(MainApp.class.getResource("/cl/biblioteca/view/main.fxml"));
            Parent raiz = loader.load();
            MainController controlador = loader.getController();
            controlador.configurar(recursos, categorias);
            stage.setTitle("BibliotecaFX | Catálogo bibliográfico");
            stage.setMinWidth(1000);
            stage.setMinHeight(600);
            stage.setScene(new Scene(raiz));
            stage.show();
        } catch (IOException | DataAccessException e) {
            Alert alerta = new Alert(Alert.AlertType.ERROR);
            alerta.setTitle("BibliotecaFX");
            alerta.setHeaderText("No se pudo iniciar la aplicación");
            alerta.setContentText(e.getMessage());
            alerta.showAndWait();
            Platform.exit();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
