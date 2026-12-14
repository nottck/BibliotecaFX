package cl.biblioteca.model;

import java.time.LocalDate;

public interface Prestable {
    int diasPrestamo();

    default LocalDate fechaDevolucion(LocalDate fechaPrestamo) {
        return fechaPrestamo.plusDays(diasPrestamo());
    }
}
