package cl.biblioteca;

import cl.biblioteca.dao.BaseDatos;
import cl.biblioteca.dao.CategoriaDaoSqlite;
import cl.biblioteca.dao.DataAccessException;
import cl.biblioteca.dao.RecursoDaoSqlite;
import cl.biblioteca.model.Categoria;
import cl.biblioteca.model.Libro;
import cl.biblioteca.model.Recurso;
import cl.biblioteca.model.Revista;
import cl.biblioteca.repository.Repository;
import javafx.collections.ListChangeListener;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class PersistenciaTest {
    @TempDir Path carpeta;
    private BaseDatos bd;
    private CategoriaDaoSqlite categorias;
    private RecursoDaoSqlite recursos;

    @BeforeEach
    void prepararBaseDeDatos() {
        bd = new BaseDatos(carpeta.resolve("biblioteca.db"));
        bd.inicializar();
        categorias = new CategoriaDaoSqlite(bd);
        recursos = new RecursoDaoSqlite(bd);
    }

    @Test
    void crudCompletoYPersistenciaDespuesDeReconectar() {
        Categoria categoria = categorias.listar().get(0);
        recursos.insertar(new Libro(0, "L-01", "Programación", "P. Soto", 2020, 5, categoria));
        Recurso creado = recursos.listar().get(0);
        assertInstanceOf(Libro.class, creado);
        assertEquals(14, creado.diasPrestamo());
        assertTrue(creado.getId() > 0);

        recursos.actualizar(new Revista(creado.getId(), "R-01", "Tecnología", "Ed. Sur",
                2022, 2, categoria));
        BaseDatos segundaConexion = new BaseDatos(bd.getArchivo());
        segundaConexion.inicializar();
        RecursoDaoSqlite lectura = new RecursoDaoSqlite(segundaConexion);
        Recurso editado = lectura.buscarPorId(creado.getId()).orElseThrow();
        assertInstanceOf(Revista.class, editado);
        assertEquals("R-01", editado.getCodigo());
        assertEquals("Tecnología", editado.getTitulo());
        assertEquals(2, editado.getStock());
        assertEquals(7, editado.diasPrestamo());

        lectura.eliminar(editado.getId());
        assertTrue(recursos.buscarPorId(editado.getId()).isEmpty());
        assertThrows(DataAccessException.class, () -> recursos.eliminar(editado.getId()));
    }

    @Test
    void crudCategoriaYRestriccionForanea() {
        categorias.insertar(new Categoria(0, "Arte"));
        Categoria nueva = categorias.listar().stream().filter(c -> c.getNombre().equals("Arte")).findFirst().orElseThrow();
        categorias.actualizar(new Categoria(nueva.getId(), "Artes visuales"));
        Categoria actualizada = categorias.buscarPorId(nueva.getId()).orElseThrow();
        assertEquals("Artes visuales", actualizada.getNombre());
        recursos.insertar(new Libro(0, "L-01", "Pintura", "Autor", 2020, 1, actualizada));
        assertThrows(DataAccessException.class, () -> categorias.eliminar(actualizada.getId()));
        recursos.eliminar(recursos.listar().getFirst().getId());
        categorias.eliminar(actualizada.getId());
        assertTrue(categorias.buscarPorId(actualizada.getId()).isEmpty());
    }

    @Test
    void evitaDuplicadosYGuardaTextoConComillas() {
        Categoria categoria = categorias.listar().get(0);
        recursos.insertar(new Libro(0, "L-01", "Historia de O'Connor", "Autor", 2020, 1, categoria));
        assertEquals("Historia de O'Connor", recursos.listar().getFirst().getTitulo());
        assertThrows(DataAccessException.class,
                () -> recursos.insertar(new Libro(0, "l-01", "Otro", "Autor", 2020, 1, categoria)));
        assertEquals(1, recursos.listar().size());
    }

    @Test
    void repositoryActualizaColeccionObservableTrasCadaOperacion() {
        Repository<Recurso> repository = new Repository<>(recursos);
        Categoria categoria = categorias.listar().get(0);
        repository.recargar();
        AtomicInteger notificaciones = new AtomicInteger();
        repository.registros().addListener((ListChangeListener<Recurso>) cambio -> notificaciones.incrementAndGet());
        repository.insertar(new Libro(0, "L-02", "Biología", "Autor", 2023, 2, categoria));
        assertEquals(1, repository.registros().size());
        Recurso r = repository.registros().getFirst();
        repository.actualizar(new Libro(r.getId(), r.getCodigo(), r.getTitulo(), r.getAutor(), 2023, 6, categoria));
        assertEquals(6, repository.registros().getFirst().getStock());
        repository.eliminar(r.getId());
        assertTrue(repository.registros().isEmpty());
        assertTrue(notificaciones.get() >= 3);
    }
}
