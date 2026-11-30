package ec.edu.unl.edurent.dominio;

import ec.edu.unl.edurent.excepciones.ValidacionDominioException;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class PuntoEntrega {
    private static int contadorPuntos = 0;

    private final String idPunto;
    private String campusUniversitario;
    private String ubicacionEspecifica;
    private String horarioAtencion;
    private final List<Transaccion> encuentros;

    public PuntoEntrega(String campusUniversitario, String ubicacionEspecifica, String horarioAtencion) {
        if (campusUniversitario == null || campusUniversitario.isBlank()
                || ubicacionEspecifica == null || ubicacionEspecifica.isBlank()
                || horarioAtencion == null || horarioAtencion.isBlank()) {
            throw new ValidacionDominioException("Todos los datos del punto de entrega son obligatorios.");
        }
        contadorPuntos++;
        this.idPunto = String.format("PTO-%02d", contadorPuntos);
        this.campusUniversitario = campusUniversitario.trim();
        this.ubicacionEspecifica = ubicacionEspecifica.trim();
        this.horarioAtencion = horarioAtencion.trim();
        this.encuentros = new ArrayList<>();
    }

    public boolean verificarDisponibilidad() {
        return verificarDisponibilidad(LocalTime.now());
    }

    public boolean verificarDisponibilidad(LocalTime hora) {
        try {
            String[] partes = horarioAtencion.split("-");
            LocalTime inicio = LocalTime.parse(partes[0].trim());
            LocalTime fin = LocalTime.parse(partes[1].trim());
            return !hora.isBefore(inicio) && !hora.isAfter(fin);
        } catch (Exception e) {
            return false;
        }
    }

    public void registrarEncuentro(Transaccion transaccion) {
        if (transaccion == null) {
            throw new ValidacionDominioException("La transacción del encuentro no puede ser nula.");
        }
        encuentros.add(transaccion);
    }

    public String getIdPunto() { return idPunto; }
    public String getCampusUniversitario() { return campusUniversitario; }
    public String getUbicacionEspecifica() { return ubicacionEspecifica; }
    public String getHorarioAtencion() { return horarioAtencion; }

    public List<Transaccion> getEncuentros() {
        return Collections.unmodifiableList(encuentros);
    }

    @Override
    public String toString() {
        return idPunto + " - " + campusUniversitario + " (" + ubicacionEspecifica + ", " + horarioAtencion + ")";
    }
}