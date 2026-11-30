package ec.edu.unl.edurent.excepciones;

public class ValidacionDominioException extends RuntimeException {
    public ValidacionDominioException(String mensaje) {
        super(mensaje);
    }
}