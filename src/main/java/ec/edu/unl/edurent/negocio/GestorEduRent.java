package ec.edu.unl.edurent.negocio;

import ec.edu.unl.edurent.dominio.*;
import ec.edu.unl.edurent.excepciones.OperacionInvalidaException;
import ec.edu.unl.edurent.excepciones.ValidacionDominioException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class GestorEduRent {
    private final List<Estudiante> estudiantes;
    private final List<Articulo> catalogoArticulos;
    private final List<PuntoEntrega> puntosEntrega;
    private final List<Transaccion> transacciones;

    public GestorEduRent() {
        this.estudiantes = new ArrayList<>();
        this.catalogoArticulos = new ArrayList<>();
        this.puntosEntrega = new ArrayList<>();
        this.transacciones = new ArrayList<>();

        // Puntos de entrega universitarios disponibles
        this.puntosEntrega.add(new PuntoEntrega("Campus La Argelia (UNL)", "Biblioteca Planta Baja", "08:00-18:00"));
        this.puntosEntrega.add(new PuntoEntrega("Campus San Cayetano (UTPL)", "Hall Edificio Central", "08:00-19:00"));
    }

    public Estudiante registrarEstudiante(String nombres, String apellidos, String correo, String universidad) {
        if (correo != null && existeCorreoRegistrado(correo.trim())) {
            throw new ValidacionDominioException("Ya existe una cuenta registrada con el correo: " + correo);
        }
        Estudiante est = new Estudiante(nombres, apellidos, correo, universidad);
        est.registrarPerfil();
        estudiantes.add(est);
        return est;
    }

    public Estudiante iniciarSesionPorCorreo(String correo) {
        if (correo == null || correo.isBlank()) {
            throw new ValidacionDominioException("Debe ingresar su correo institucional para iniciar sesión.");
        }
        String correoLimpio = correo.trim();
        for (Estudiante est : estudiantes) {
            if (est.getCorreoInstitucional().equalsIgnoreCase(correoLimpio)) {
                return est;
            }
        }
        throw new ValidacionDominioException("No se encontró ninguna cuenta con el correo: " + correoLimpio);
    }

    private boolean existeCorreoRegistrado(String correo) {
        for (Estudiante est : estudiantes) {
            if (est.getCorreoInstitucional().equalsIgnoreCase(correo)) {
                return true;
            }
        }
        return false;
    }

    public void publicarArticulo(Estudiante propietario, Articulo articulo) {
        if (propietario == null || articulo == null) {
            throw new ValidacionDominioException("El propietario y el artículo son obligatorios.");
        }
        propietario.publicarArticulo(articulo);
        catalogoArticulos.add(articulo);
    }

    public Estudiante obtenerPropietarioDeArticulo(Articulo articulo) {
        if (articulo == null) {
            throw new ValidacionDominioException("El artículo no puede ser nulo.");
        }
        for (Estudiante est : estudiantes) {
            if (est.getArticulosPublicados().contains(articulo)) {
                return est;
            }
        }
        return null;
    }

    public Transaccion crearAlquiler(String idArrendatario, String idArticulo, int indicePunto,
                                     LocalDate fechaInicio, LocalDate fechaFin) {
        Estudiante arrendatario = buscarEstudiantePorId(idArrendatario);
        Articulo articulo = buscarArticuloPorId(idArticulo);

        Estudiante propietario = obtenerPropietarioDeArticulo(articulo);
        if (propietario != null && propietario.getIdEstudiante().equals(arrendatario.getIdEstudiante())) {
            throw new OperacionInvalidaException("No puedes alquilar un artículo publicado por ti mismo.");
        }

        if (indicePunto < 0 || indicePunto >= puntosEntrega.size()) {
            throw new ValidacionDominioException("Índice de punto de entrega fuera de rango (0 a " + (puntosEntrega.size() - 1) + ").");
        }
        PuntoEntrega punto = puntosEntrega.get(indicePunto);

        Transaccion trx = new Transaccion(arrendatario, articulo, punto, fechaInicio, fechaFin, Transaccion.TIPO_ALQUILER);
        trx.iniciarTransaccion();
        transacciones.add(trx);
        return trx;
    }

    public Articulo buscarArticuloPorId(String idArticulo) {
        if (idArticulo == null || idArticulo.isBlank()) {
            throw new ValidacionDominioException("Debe ingresar un ID de artículo válido.");
        }
        for (Articulo art : catalogoArticulos) {
            if (art.getIdArticulo().equalsIgnoreCase(idArticulo.trim())) {
                return art;
            }
        }
        throw new ValidacionDominioException("No existe un artículo con el ID: " + idArticulo);
    }

    public Transaccion buscarTransaccionPorId(String idTransaccion) {
        if (idTransaccion == null || idTransaccion.isBlank()) {
            throw new ValidacionDominioException("Debe ingresar un ID de transacción válido.");
        }
        for (Transaccion trx : transacciones) {
            if (trx.getIdTransaccion().equalsIgnoreCase(idTransaccion.trim())) {
                return trx;
            }
        }
        throw new ValidacionDominioException("No existe una transacción con el ID: " + idTransaccion);
    }

    public Estudiante buscarEstudiantePorId(String idEstudiante) {
        if (idEstudiante == null || idEstudiante.isBlank()) {
            throw new ValidacionDominioException("Debe ingresar un ID de estudiante válido.");
        }
        for (Estudiante est : estudiantes) {
            if (est.getIdEstudiante().equalsIgnoreCase(idEstudiante.trim())) {
                return est;
            }
        }
        throw new ValidacionDominioException("No existe un estudiante con el ID: " + idEstudiante);
    }

    public List<Estudiante> getEstudiantes() {
        return Collections.unmodifiableList(estudiantes);
    }

    public List<Articulo> getCatalogoArticulos() {
        return Collections.unmodifiableList(catalogoArticulos);
    }

    public List<PuntoEntrega> getPuntosEntrega() {
        return Collections.unmodifiableList(puntosEntrega);
    }

    public List<Transaccion> getTransacciones() {
        return Collections.unmodifiableList(transacciones);
    }
}