package cl.biblioteca.model;

public class Revista extends Recurso {
    public Revista(int id, String codigo, String titulo, String autor, int anio,
                   int stock, Categoria categoria) {
        super(id, codigo, titulo, autor, anio, stock, categoria);
    }

    @Override
    public TipoRecurso getTipo() { return TipoRecurso.REVISTA; }

    @Override
    public int diasPrestamo() { return 7; }
}
