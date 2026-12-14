package cl.biblioteca.model;

public final class RecursoFactory {
    private RecursoFactory() {}

    public static Recurso crear(TipoRecurso tipo, int id, String codigo, String titulo,
                                 String autor, int anio, int stock, Categoria categoria) {
        if (tipo == null) throw new IllegalArgumentException("Selecciona el tipo de recurso.");
        return switch (tipo) {
            case LIBRO -> new Libro(id, codigo, titulo, autor, anio, stock, categoria);
            case REVISTA -> new Revista(id, codigo, titulo, autor, anio, stock, categoria);
        };
    }
}
