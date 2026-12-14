package cl.biblioteca.controller;

import cl.biblioteca.dao.DataAccessException;
import cl.biblioteca.model.Categoria;
import cl.biblioteca.model.Recurso;
import cl.biblioteca.model.RecursoFactory;
import cl.biblioteca.model.TipoRecurso;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.time.Year;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

public class RecursoFormController {
    @FXML private Label lblTitulo;
    @FXML private Label lblError;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtTitulo;
    @FXML private TextField txtAutor;
    @FXML private TextField txtAnio;
    @FXML private TextField txtStock;
    @FXML private ComboBox<TipoRecurso> cmbTipo;
    @FXML private ComboBox<Categoria> cmbCategoria;
    @FXML private Button btnGuardar;
    @FXML private Button btnCancelar;
    private int id;
    private Recurso resultado;
    private Consumer<Recurso> accionGuardar;

    @FXML
    private void initialize() {
        cmbTipo.setItems(FXCollections.observableArrayList(TipoRecurso.values()));
        cmbTipo.setValue(TipoRecurso.LIBRO);
        txtAnio.setText(String.valueOf(Year.now().getValue()));
        txtStock.setText("1");
        lblError.setText("");
        btnGuardar.setDefaultButton(true);
        btnCancelar.setCancelButton(true);
    }

    public void configurar(List<Categoria> categorias, Recurso original, Consumer<Recurso> accionGuardar) {
        this.accionGuardar = accionGuardar;
        cmbCategoria.setItems(FXCollections.observableArrayList(categorias));
        if (original == null) {
            lblTitulo.setText("Registrar recurso");
            id = 0;
            return;
        }
        lblTitulo.setText("Editar recurso");
        id = original.getId();
        txtCodigo.setText(original.getCodigo());
        txtTitulo.setText(original.getTitulo());
        txtAutor.setText(original.getAutor());
        txtAnio.setText(String.valueOf(original.getAnio()));
        txtStock.setText(String.valueOf(original.getStock()));
        cmbTipo.setValue(original.getTipo());
        for (Categoria categoria : categorias) {
            if (categoria.getId() == original.getCategoria().getId()) {
                cmbCategoria.setValue(categoria);
                break;
            }
        }
    }

    @FXML
    private void guardar() {
        lblError.setText("");
        try {
            int anio = Integer.parseInt(txtAnio.getText().trim());
            int stock = Integer.parseInt(txtStock.getText().trim());
            Recurso candidato = RecursoFactory.crear(cmbTipo.getValue(), id, txtCodigo.getText(),
                    txtTitulo.getText(), txtAutor.getText(), anio, stock, cmbCategoria.getValue());
            accionGuardar.accept(candidato);
            resultado = candidato;
            cerrar();
        } catch (NumberFormatException e) {
            lblError.setText("El año y el stock deben ser números enteros.");
        } catch (IllegalArgumentException | DataAccessException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() { cerrar(); }

    private void cerrar() { ((Stage) txtCodigo.getScene().getWindow()).close(); }

    public Optional<Recurso> resultado() { return Optional.ofNullable(resultado); }
}
