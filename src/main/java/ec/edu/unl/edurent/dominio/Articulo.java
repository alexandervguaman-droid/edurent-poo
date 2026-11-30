package ec.edu.unl.edurent.dominio;

import ec.edu.unl.edurent.excepciones.ValidacionDominioException;

public abstract class Articulo {
    public static final double PORCENTAJE_GARANTIA = 0.30;
    public static final String DISPONIBLE = "DISPONIBLE";
    public static final String ALQUILADO = "ALQUILADO";
    public static final String NO_DISPONIBLE = "NO_DISPONIBLE";

    private static int contadorArticulos = 0;

    protected final String idArticulo;
    protected String titulo;
    protected String descripcion;
    protected double precioEstimado;
    protected String estadoDisponibilidad;

    protected Articulo(String titulo, String descripcion, double precioEstimado) {
        setTitulo(titulo);
        setDescripcion(descripcion);
        setPrecioEstimado(precioEstimado);
        this.estadoDisponibilidad = DISPONIBLE;
        contadorArticulos++;
        this.idArticulo = String.format("ART-%03d", contadorArticulos);
    }

    public abstract double calcularValorGarantia();

    public String mostrarDetalles() {
        return String.format("[%s] %s | Precio est.: $%.2f | Estado: %s | Garantía: $%.2f",
                idArticulo, titulo, precioEstimado, estadoDisponibilidad, calcularValorGarantia());
    }

    public boolean isDisponible() {
        return DISPONIBLE.equals(this.estadoDisponibilidad);
    }

    public void actualizarEstado(String nuevoEstado) {
        if (nuevoEstado == null || nuevoEstado.isBlank()) {
            throw new ValidacionDominioException("El estado del artículo no puede estar vacío.");
        }
        this.estadoDisponibilidad = nuevoEstado.trim();
    }

    public static int getContadorArticulos() {
        return contadorArticulos;
    }

    public String getIdArticulo() { return idArticulo; }
    public String getTitulo() { return titulo; }
    public String getDescripcion() { return descripcion; }
    public double getPrecioEstimado() { return precioEstimado; }
    public String getEstadoDisponibilidad() { return estadoDisponibilidad; }

    public void setTitulo(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ValidacionDominioException("El título del artículo no puede estar vacío.");
        }
        this.titulo = titulo.trim();
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.isBlank()) {
            throw new ValidacionDominioException("La descripción del artículo no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public void setPrecioEstimado(double precioEstimado) {
        if (precioEstimado <= 0) {
            throw new ValidacionDominioException("El precio estimado debe ser mayor que cero. Valor recibido: " + precioEstimado);
        }
        this.precioEstimado = precioEstimado;
    }
}