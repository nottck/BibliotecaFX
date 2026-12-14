package cl.biblioteca.model;

public enum TipoRecurso {
    LIBRO("Libro"), REVISTA("Revista");

    private final String nombre;

    TipoRecurso(String nombre) { this.nombre = nombre; }

    @Override
    public String toString() { return nombre; }
}
