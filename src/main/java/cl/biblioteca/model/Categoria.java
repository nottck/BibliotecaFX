package cl.biblioteca.model;

public class Categoria {
    private final int id;
    private final String nombre;

    public Categoria(int id, String nombre) {
        if (id < 0) {
            throw new IllegalArgumentException("El identificador no puede ser negativo.");
        }
        if (nombre == null || nombre.isBlank() || nombre.trim().length() > 80) {
            throw new IllegalArgumentException("La categoría debe tener entre 1 y 80 caracteres.");
        }
        this.id = id;
        this.nombre = nombre.trim();
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }

    @Override
    public String toString() { return nombre; }
}
