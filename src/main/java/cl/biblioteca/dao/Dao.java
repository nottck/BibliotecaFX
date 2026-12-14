package cl.biblioteca.dao;

import java.util.List;
import java.util.Optional;

public interface Dao<T> {
    List<T> listar();
    Optional<T> buscarPorId(int id);
    void insertar(T entidad);
    void actualizar(T entidad);
    void eliminar(int id);
}
