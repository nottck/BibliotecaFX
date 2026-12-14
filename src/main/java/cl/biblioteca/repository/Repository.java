package cl.biblioteca.repository;

import cl.biblioteca.dao.Dao;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.Optional;

public final class Repository<T> {
    private final Dao<T> dao;
    private final ObservableList<T> registros = FXCollections.observableArrayList();
    private final ObservableList<T> vista = FXCollections.unmodifiableObservableList(registros);

    public Repository(Dao<T> dao) { this.dao = dao; }

    public ObservableList<T> registros() { return vista; }

    public void recargar() { registros.setAll(dao.listar()); }

    public Optional<T> buscarPorId(int id) { return dao.buscarPorId(id); }

    public void insertar(T entidad) {
        dao.insertar(entidad);
        recargar();
    }

    public void actualizar(T entidad) {
        dao.actualizar(entidad);
        recargar();
    }

    public void eliminar(int id) {
        dao.eliminar(id);
        recargar();
    }
}
