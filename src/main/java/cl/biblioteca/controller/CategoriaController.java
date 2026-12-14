package cl.biblioteca.controller;

import cl.biblioteca.dao.DataAccessException;
import cl.biblioteca.model.Categoria;
import cl.biblioteca.repository.Repository;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CategoriaController {
    @FXML private TableView<Categoria> tablaCategorias;
    @FXML private TableColumn<Categoria, Number> colId;
    @FXML private TableColumn<Categoria, String> colNombre;
    @FXML private TextField txtNombre;
    @FXML private Label lblMensaje;
    @FXML private Button btnAgregar;
    @FXML private Button btnGuardar;
    @FXML private Button btnEliminar;
    @FXML private Button btnLimpiar;
    @FXML private Button btnCerrar;

    private Repository<Categoria> categorias;

    @FXML
    private void initialize() {
        colId.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().getId()));
        colNombre.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getNombre()));
        btnGuardar.disableProperty().bind(tablaCategorias.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaCategorias.getSelectionModel().selectedItemProperty().isNull());
        tablaCategorias.getSelectionModel().selectedItemProperty().addListener((obs, anterior, actual) -> {
            txtNombre.setText(actual == null ? "" : actual.getNombre());
            lblMensaje.setText("");
        });
        tablaCategorias.setPlaceholder(new Label("No hay categorías registradas."));
    }

    public void configurar(Repository<Categoria> categorias) {
        this.categorias = categorias;
        tablaCategorias.setItems(categorias.registros());
        // El listado observable es de solo lectura; se desactiva la ordenación local.
        colId.setSortable(false);
        colNombre.setSortable(false);
        categorias.recargar();
    }

    @FXML
    private void agregar() {
        try {
            categorias.insertar(new Categoria(0, txtNombre.getText()));
            limpiar();
            lblMensaje.setText("Categoría agregada.");
        } catch (IllegalArgumentException | DataAccessException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void guardar() {
        Categoria actual = tablaCategorias.getSelectionModel().getSelectedItem();
        if (actual == null) return;
        try {
            categorias.actualizar(new Categoria(actual.getId(), txtNombre.getText()));
            limpiar();
            lblMensaje.setText("Categoría actualizada.");
        } catch (IllegalArgumentException | DataAccessException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Categoria actual = tablaCategorias.getSelectionModel().getSelectedItem();
        if (actual == null) return;
        if (!Dialogos.confirmar(tablaCategorias.getScene().getWindow(),
                "¿Eliminar la categoría «" + actual.getNombre() + "»?")) return;
        try {
            categorias.eliminar(actual.getId());
            limpiar();
            lblMensaje.setText("Categoría eliminada.");
        } catch (DataAccessException e) {
            lblMensaje.setText(e.getMessage());
        }
    }

    @FXML
    private void limpiar() {
        tablaCategorias.getSelectionModel().clearSelection();
        txtNombre.clear();
        lblMensaje.setText("");
        txtNombre.requestFocus();
    }

    @FXML
    private void cerrar() { ((Stage) txtNombre.getScene().getWindow()).close(); }
}
