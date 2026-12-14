package cl.biblioteca.model;

import java.time.Year;
import java.util.Locale;

public abstract class Recurso implements Prestable {
    private final int id;
    private final String codigo;
    private final String titulo;
    private final String autor;
    private final int anio;
    private final int stock;
    private final Categoria categoria;

    protected Recurso(int id, String codigo, String titulo, String autor, int anio,
                      int stock, Categoria categoria) {
        if (id < 0) throw new IllegalArgumentException("Identificador inválido.");
        String codigoLimpio = validarTexto(codigo, "Código", 24).toUpperCase(Locale.ROOT);
        if (!codigoLimpio.matches("[A-Z0-9-]{1,24}")) {
            throw new IllegalArgumentException("El código solo admite letras, números y guiones.");
        }
        if (anio < 1450 || anio > Year.now().getValue()) {
            throw new IllegalArgumentException("El año debe estar entre 1450 y " + Year.now().getValue() + ".");
        }
        if (stock < 0 || stock > 99999) {
            throw new IllegalArgumentException("El stock debe estar entre 0 y 99999.");
        }
        if (categoria == null || categoria.getId() <= 0) {
            throw new IllegalArgumentException("Selecciona una categoría registrada.");
        }
        this.id = id;
        this.codigo = codigoLimpio;
        this.titulo = validarTexto(titulo, "Título", 150);
        this.autor = validarTexto(autor, "Autor o editorial", 120);
        this.anio = anio;
        this.stock = stock;
        this.categoria = categoria;
    }

    private static String validarTexto(String valor, String campo, int maximo) {
        if (valor == null || valor.isBlank() || valor.trim().length() > maximo) {
            throw new IllegalArgumentException(campo + ": ingresa entre 1 y " + maximo + " caracteres.");
        }
        return valor.trim();
    }

    public int getId() { return id; }
    public String getCodigo() { return codigo; }
    public String getTitulo() { return titulo; }
    public String getAutor() { return autor; }
    public int getAnio() { return anio; }
    public int getStock() { return stock; }
    public Categoria getCategoria() { return categoria; }
    public abstract TipoRecurso getTipo();

    public boolean disponible() { return stock > 0; }

    // Sobrecarga: permite buscar con o sin distinción de mayúsculas.
    public boolean coincide(String criterio) { return coincide(criterio, false); }

    public boolean coincide(String criterio, boolean distinguirMayusculas) {
        String consulta = criterio == null ? "" : criterio.trim();
        String datos = codigo + " " + titulo + " " + autor + " " + categoria.getNombre()
                + " " + getTipo() + " " + anio;
        if (!distinguirMayusculas) {
            consulta = consulta.toLowerCase(Locale.ROOT);
            datos = datos.toLowerCase(Locale.ROOT);
        }
        return datos.contains(consulta);
    }
}
