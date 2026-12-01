package ec.edu.unl.edurent.dominio;

import ec.edu.unl.edurent.excepciones.OperacionInvalidaException;
import ec.edu.unl.edurent.excepciones.ValidacionDominioException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Estudiante implements Calificable {
    public static final float REPUTACION_MAXIMA = 5.0f;
    private static final List<String> DOMINIOS_PERMITIDOS = List.of("@unl.edu.ec", "@utpl.edu.ec");
    private static int contadorEstudiantes = 0;

    private final String idEstudiante;
    private String nombres;
    private String apellidos;
    private String correoInstitucional;
    private String universidad;
    private float reputacion;
    private int totalCalificaciones;
    private boolean registrado;
    private final List<Articulo> articulosPublicados;

    public Estudiante(String nombres, String apellidos, String correoInstitucional, String universidad) {
        setNombres(nombres);
        setApellidos(apellidos);
        setCorreoInstitucional(correoInstitucional);
        setUniversidad(universidad);
        this.reputacion = 0f;
        this.totalCalificaciones = 0;
        this.registrado = false;
        this.articulosPublicados = new ArrayList<>();
        contadorEstudiantes++;
        this.idEstudiante = String.format("EST-%03d", contadorEstudiantes);
    }

    public void registrarPerfil() {
        if (!verificarCorreoDominio()) {
            throw new ValidacionDominioException("Dominio institucional no permitido: " + correoInstitucional);
        }
        this.registrado = true;
    }

    public boolean verificarCorreoDominio() {
        if (correoInstitucional == null) return false;
        String correoLower = correoInstitucional.toLowerCase();
        return DOMINIOS_PERMITIDOS.stream().anyMatch(correoLower::endsWith);
    }

    public void publicarArticulo(Articulo articulo) {
        if (!registrado) {
            throw new OperacionInvalidaException("El estudiante debe registrar su perfil antes de publicar artículos.");
        }
        if (articulo == null) {
            throw new ValidacionDominioException("El artículo a publicar no puede ser nulo.");
        }
        articulosPublicados.add(articulo);
    }

    @Override
    public void registrarCalificacion(int estrellas) {
        if (estrellas < 1 || estrellas > REPUTACION_MAXIMA) {
            throw new ValidacionDominioException("La calificación debe estar entre 1 y 5. Valor recibido: " + estrellas);
        }
        float sumaTotal = (this.reputacion * this.totalCalificaciones) + estrellas;
        this.totalCalificaciones++;
        this.reputacion = sumaTotal / this.totalCalificaciones;
    }

    @Override
    public double obtenerPromedio() {
        return this.reputacion;
    }

    public static int getContadorEstudiantes() {
        return contadorEstudiantes;
    }

    public String getIdEstudiante() { return idEstudiante; }
    public String getNombres() { return nombres; }
    public String getApellidos() { return apellidos; }
    public String getCorreoInstitucional() { return correoInstitucional; }
    public String getUniversidad() { return universidad; }
    public float getReputacion() { return reputacion; }
    public int getTotalCalificaciones() { return totalCalificaciones; }
    public boolean isRegistrado() { return registrado; }

    public List<Articulo> getArticulosPublicados() {
        return Collections.unmodifiableList(articulosPublicados);
    }

    public void setNombres(String nombres) {
        if (nombres == null || nombres.isBlank()) {
            throw new ValidacionDominioException("Los nombres del estudiante no pueden estar vacíos.");
        }
        this.nombres = nombres.trim();
    }

    public void setApellidos(String apellidos) {
        if (apellidos == null || apellidos.isBlank()) {
            throw new ValidacionDominioException("Los apellidos del estudiante no pueden estar vacíos.");
        }
        this.apellidos = apellidos.trim();
    }

    public void setCorreoInstitucional(String correoInstitucional) {
        if (correoInstitucional == null || correoInstitucional.isBlank()) {
            throw new ValidacionDominioException("El correo institucional no puede estar vacío.");
        }
        String limpio = correoInstitucional.trim();
        boolean valido = DOMINIOS_PERMITIDOS.stream().anyMatch(d -> limpio.toLowerCase().endsWith(d));
        if (!valido) {
            throw new ValidacionDominioException("Dominio institucional no permitido (use @unl.edu.ec o @utpl.edu.ec): " + limpio);
        }
        this.correoInstitucional = limpio;
    }

    public void setUniversidad(String universidad) {
        if (universidad == null || universidad.isBlank()) {
            throw new ValidacionDominioException("La universidad no puede estar vacía.");
        }
        this.universidad = universidad.trim();
    }

    @Override
    public String toString() {
        return idEstudiante + " - " + nombres + " " + apellidos + " (" + universidad + ")";
    }
}