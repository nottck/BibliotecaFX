package cl.biblioteca;

import cl.biblioteca.model.Categoria;
import cl.biblioteca.model.Libro;
import cl.biblioteca.model.Recurso;
import cl.biblioteca.model.Revista;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ModeloTest {
    private final Categoria categoria = new Categoria(1, "Literatura");

    @Test
    void aplicaPolimorfismoEnLaColeccion() {
        List<Recurso> recursos = List.of(
                new Libro(1, "L-01", "Cuentos", "Ana Pérez", 2020, 3, categoria),
                new Revista(2, "R-01", "Ciencia", "Editorial Norte", 2021, 0, categoria));
        assertEquals(14, recursos.get(0).diasPrestamo());
        assertEquals(7, recursos.get(1).diasPrestamo());
        assertEquals(LocalDate.of(2026, 1, 15),
                recursos.get(0).fechaDevolucion(LocalDate.of(2026, 1, 1)));
        assertTrue(recursos.get(0).disponible());
        assertFalse(recursos.get(1).disponible());
    }

    @Test
    void filtraConSobrecarga() {
        Recurso libro = new Libro(0, "lib-01", "Programación", "Ana Pérez", 2020, 3, categoria);
        assertEquals("LIB-01", libro.getCodigo());
        assertTrue(libro.coincide("programación"));
        assertTrue(libro.coincide("literatura"));
        assertFalse(libro.coincide("programación", true));
    }

    @Test
    void rechazaCamposInvalidos() {
        assertThrows(IllegalArgumentException.class,
                () -> new Libro(0, "L01", "", "Autor", 2020, 3, categoria));
        assertThrows(IllegalArgumentException.class,
                () -> new Libro(0, "L01", "Título", "Autor", 2020, -1, categoria));
        assertThrows(IllegalArgumentException.class,
                () -> new Revista(0, "R01", "Título", "Autor", 2020, 1, null));
        assertThrows(IllegalArgumentException.class, () -> new Categoria(0, " "));
    }
}
