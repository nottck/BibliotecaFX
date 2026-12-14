package cl.biblioteca.controller;

import cl.biblioteca.dao.DataAccessException;
import cl.biblioteca.model.Categoria;
import cl.biblioteca.model.Recurso;
import cl.biblioteca.repository.Repository;
import javafx.beans.property.ReadOnlyIntegerWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.collections.ListChangeListener;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.io.IOException;
import java.util.function.Consumer;

public class MainController {
    @FXML private TextField txtBuscar;
    @FXML private TableView<Recurso> tablaRecursos;
    @FXML private TableColumn<Recurso, String> colCodigo;
    @FXML private TableColumn<Recurso, String> colTitulo;
    @FXML private TableColumn<Recurso, String> colAutor;
    @FXML private TableColumn<Recurso, String> colTipo;
    @FXML private TableColumn<Recurso, Number> colAnio;
    @FXML private TableColumn<Recurso, String> colCategoria;
    @FXML private TableColumn<Recurso, Number> colStock;
    @FXML private TableColumn<Recurso, Number> colPlazo;
    @FXML private Button btnNuevo;
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;
    @FXML private Button btnCategorias;
    @FXML private Button btnActualizar;
    @FXML private Label lblTotal;
    @FXML private Label lblEjemplares;
    @FXML private Label lblDisponibles;
    @FXML private Label lblEstado;

    private Repository<Recurso> recursos;
    private Repository<Categoria> categorias;
    private FilteredList<Recurso> filtrados;

    @FXML
    private void initialize() {
        colCodigo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCodigo()));
        colTitulo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTitulo()));
        colAutor.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getAutor()));
        colTipo.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getTipo().toString()));
        colAnio.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().getAnio()));
        colCategoria.setCellValueFactory(c -> new ReadOnlyStringWrapper(c.getValue().getCategoria().getNombre()));
        colStock.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().getStock()));
        colPlazo.setCellValueFactory(c -> new ReadOnlyIntegerWrapper(c.getValue().diasPrestamo()));

        btnEditar.disableProperty().bind(tablaRecursos.getSelectionModel().selectedItemProperty().isNull());
        btnEliminar.disableProperty().bind(tablaRecursos.getSelectionModel().selectedItemProperty().isNull());
        txtBuscar.textProperty().addListener((obs, anterior, actual) -> aplicarFiltro());
        tablaRecursos.setPlaceholder(new Label("No hay recursos para mostrar."));
        lblEstado.setText("Catálogo listo");
    }

    public void configurar(Repository<Recurso> recursos, Repository<Categoria> categorias) {
        this.recursos = recursos;
        this.categorias = categorias;
        filtrados = new FilteredList<>(recursos.registros(), r -> true);
        SortedList<Recurso> ordenados = new SortedList<>(filtrados);
        ordenados.comparatorProperty().bind(tablaRecursos.comparatorProperty());
        tablaRecursos.setItems(ordenados);
        recursos.registros().addListener((ListChangeListener<Recurso>) cambio -> actualizarResumen());
        filtrados.addListener((ListChangeListener<Recurso>) cambio -> actualizarResumen());
        recursos.recargar();
        categorias.recargar();
        aplicarFiltro();
    }

    private void aplicarFiltro() {
        if (filtrados == null) return;
        String consulta = txtBuscar.getText();
        filtrados.setPredicate(recurso -> recurso.coincide(consulta));
        actualizarResumen();
    }

    private void actualizarResumen() {
        int disponibles = 0;
        long ejemplares = 0;
        for (Recurso recurso : recursos.registros()) {
            ejemplares += recurso.getStock();
            if (recurso.disponible()) disponibles++;
        }
        lblTotal.setText(String.valueOf(recursos.registros().size()));
        lblEjemplares.setText(String.valueOf(ejemplares));
        lblDisponibles.setText(String.valueOf(disponibles));
        lblEstado.setText("Mostrando " + filtrados.size() + " de " + recursos.registros().size() + " recursos");
    }

    private Window ventana() { return tablaRecursos.getScene().getWindow(); }

    @FXML
    private void nuevo() {
        try {
            categorias.recargar();
            if (categorias.registros().isEmpty()) {
                Dialogos.error(ventana(), "Primero debes registrar al menos una categoría.");
                return;
            }
            abrirFormulario(null);
        } catch (DataAccessException e) {
            Dialogos.error(ventana(), e.getMessage());
        }
    }

    @FXML
    private void editar() {
        Recurso seleccionado = tablaRecursos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        try {
            categorias.recargar();
            abrirFormulario(seleccionado);
        } catch (DataAccessException e) {
            Dialogos.error(ventana(), e.getMessage());
        }
    }

    private void abrirFormulario(Recurso seleccionado) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/biblioteca/view/recurso-form.fxml"));
            Parent raiz = loader.load();
            RecursoFormController controlador = loader.getController();
            Consumer<Recurso> accion = seleccionado == null ? recursos::insertar : recursos::actualizar;
            controlador.configurar(categorias.registros(), seleccionado, accion);
            mostrarModal(raiz, seleccionado == null ? "Nuevo recurso" : "Editar recurso");
            controlador.resultado().ifPresent(r -> lblEstado.setText("Recurso guardado: " + r.getCodigo()));
        } catch (IOException e) {
            Dialogos.error(ventana(), "No se pudo abrir el formulario: " + e.getMessage());
        }
    }

    @FXML
    private void eliminar() {
        Recurso seleccionado = tablaRecursos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) return;
        if (!Dialogos.confirmar(ventana(), "¿Eliminar «" + seleccionado.getTitulo() + "» del catálogo?")) return;
        try {
            recursos.eliminar(seleccionado.getId());
            lblEstado.setText("Recurso eliminado: " + seleccionado.getCodigo());
        } catch (DataAccessException e) {
            Dialogos.error(ventana(), e.getMessage());
        }
    }

    @FXML
    private void gestionarCategorias() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/cl/biblioteca/view/categorias.fxml"));
            Parent raiz = loader.load();
            CategoriaController controlador = loader.getController();
            controlador.configurar(categorias);
            mostrarModal(raiz, "Gestión de categorías");
            recursos.recargar();
            aplicarFiltro();
        } catch (IOException | DataAccessException e) {
            Dialogos.error(ventana(), "No se pudo gestionar las categorías: " + e.getMessage());
        }
    }

    @FXML
    private void actualizar() {
        try {
            categorias.recargar();
            recursos.recargar();
            aplicarFiltro();
        } catch (DataAccessException e) {
            Dialogos.error(ventana(), e.getMessage());
        }
    }

    private void mostrarModal(Parent raiz, String titulo) {
        Stage modal = new Stage();
        modal.setTitle(titulo + " | BibliotecaFX");
        modal.initOwner(ventana());
        modal.initModality(Modality.WINDOW_MODAL);
        modal.setScene(new Scene(raiz));
        modal.setResizable(false);
        modal.showAndWait();
    }
}
