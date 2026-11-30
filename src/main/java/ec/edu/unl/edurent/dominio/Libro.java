package ec.edu.unl.edurent.dominio;

import ec.edu.unl.edurent.excepciones.ValidacionDominioException;

public class Libro extends Articulo {
    public static final double PORCENTAJE_GARANTIA_LIBRO = 0.20;

    private String autor;
    private String edicion;
    private String isbn;

    public Libro(String titulo, String descripcion, double precioEstimado,
                 String autor, String edicion, String isbn) {
        super(titulo, descripcion, precioEstimado);
        setAutor(autor);
        setEdicion(edicion);
        setIsbn(isbn);
    }

    @Override
    public double calcularValorGarantia() {
        return precioEstimado * PORCENTAJE_GARANTIA_LIBRO;
    }

    @Override
    public String mostrarDetalles() {
        return super.mostrarDetalles() + " | Libro de " + autor + ", ed. " + edicion + " (ISBN: " + isbn + ")";
    }

    public String getAutor() { return autor; }
    public String getEdicion() { return edicion; }
    public String getIsbn() { return isbn; }

    public void setAutor(String autor) {
        if (autor == null || autor.isBlank()) {
            throw new ValidacionDominioException("El autor del libro no puede estar vacío.");
        }
        this.autor = autor.trim();
    }

    public void setEdicion(String edicion) {
        if (edicion == null || edicion.isBlank()) {
            throw new ValidacionDominioException("La edición del libro no puede estar vacía.");
        }
        this.edicion = edicion.trim();
    }

    public void setIsbn(String isbn) {
        if (isbn == null) {
            throw new ValidacionDominioException("El ISBN no puede ser nulo.");
        }
        String limpio = isbn.replace("-", "").trim();
        if (!limpio.matches("\\d{10}|\\d{13}")) {
            throw new ValidacionDominioException("ISBN inválido (debe tener 10 o 13 dígitos): " + isbn);
        }
        this.isbn = limpio;
    }
}