package ec.edu.unl.edurent.dominio;

public interface Calificable {
    void registrarCalificacion(int estrellas);
    double obtenerPromedio();
}