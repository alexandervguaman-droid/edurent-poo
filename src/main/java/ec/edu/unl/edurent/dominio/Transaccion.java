package ec.edu.unl.edurent.dominio;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Transaccion {
    public static final String TIPO_ALQUILER = "ALQUILER";
    public static final String TIPO_VENTA = "VENTA";
    public static final String PENDIENTE = "PENDIENTE";
    public static final String EN_CURSO = "EN_CURSO";
    public static final String ENTREGADA = "ENTREGADA";
    public static final String FINALIZADA = "FINALIZADA";
    public static final String CANCELADA = "CANCELADA";
    public static final double TARIFA_DIARIA = 0.02;

    private static int contadorTransacciones = 0;

    private final String idTransaccion;
    private final LocalDate fechaInicio;
    private final LocalDate fechaFin;
    private final String tipoTransaccion;
    private String estadoActual;
    private final double montoTotal;
    private final Estudiante arrendatario;
    private final Articulo articulo;
    private final PuntoEntrega puntoEntrega;
    private DepositoGarantia deposito;

    public Transaccion(Estudiante arrendatario, Articulo articulo, PuntoEntrega puntoEntrega,
                       LocalDate fechaInicio, LocalDate fechaFin, String tipoTransaccion) {
        if (arrendatario == null || articulo == null || puntoEntrega == null) {
            throw new IllegalArgumentException("Estudiante, artículo y punto de entrega son obligatorios.");
        }
        if (fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException("Las fechas son obligatorias.");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha fin (" + fechaFin + ") no puede ser anterior a inicio (" + fechaInicio + ").");
        }
        if (!arrendatario.isRegistrado()) {
            throw new IllegalStateException("El estudiante arrendatario debe tener su perfil registrado.");
        }
        if (!articulo.isDisponible()) {
            throw new IllegalStateException("El artículo " + articulo.getIdArticulo() + " no está disponible (estado: " + articulo.getEstadoDisponibilidad() + ").");
        }

        contadorTransacciones++;
        this.idTransaccion = String.format("TRX-%03d", contadorTransacciones);
        this.arrendatario = arrendatario;
        this.articulo = articulo;
        this.puntoEntrega = puntoEntrega;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.tipoTransaccion = (tipoTransaccion == null || tipoTransaccion.isBlank()) ? TIPO_ALQUILER : tipoTransaccion.trim().toUpperCase();
        this.estadoActual = PENDIENTE;

        long dias = Math.max(1, ChronoUnit.DAYS.between(fechaInicio, fechaFin));
        if (TIPO_ALQUILER.equals(this.tipoTransaccion)) {
            this.montoTotal = articulo.getPrecioEstimado() * TARIFA_DIARIA * dias;
            // Composición: Transaccion crea y administra el ciclo de vida de DepositoGarantia
            this.deposito = new DepositoGarantia(articulo.calcularValorGarantia());
        } else {
            this.montoTotal = articulo.getPrecioEstimado();
            this.deposito = null;
        }
    }

    public void iniciarTransaccion() {
        if (!PENDIENTE.equals(estadoActual)) {
            throw new IllegalStateException("Solo se puede iniciar una transacción en estado PENDIENTE.");
        }
        if (!articulo.isDisponible()) {
            throw new IllegalStateException("El artículo " + articulo.getIdArticulo() + " ya no está disponible.");
        }
        if (deposito != null) {
            deposito.procesarRetencion();
        }
        articulo.actualizarEstado(Articulo.ALQUILADO);
        this.estadoActual = EN_CURSO;
    }

    public void confirmarEntrega() {
        if (!EN_CURSO.equals(estadoActual)) {
            throw new IllegalStateException("La transacción debe estar EN_CURSO para confirmar entrega.");
        }
        puntoEntrega.registrarEncuentro(this);
        this.estadoActual = ENTREGADA;
    }

    public void finalizarTransaccion() {
        if (!ENTREGADA.equals(estadoActual) && !EN_CURSO.equals(estadoActual)) {
            throw new IllegalStateException("No se puede finalizar una transacción en estado " + estadoActual);
        }
        if (deposito != null && DepositoGarantia.RETENIDO.equals(deposito.getEstadoGarantia())) {
            deposito.liberarFondos();
        }
        articulo.actualizarEstado(Articulo.DISPONIBLE);
        this.estadoActual = FINALIZADA;
    }

    public void cancelarTransaccion() {
        if (FINALIZADA.equals(estadoActual) || CANCELADA.equals(estadoActual)) {
            throw new IllegalStateException("No se puede cancelar una transacción ya finalizada o cancelada.");
        }
        if (deposito != null && DepositoGarantia.RETENIDO.equals(deposito.getEstadoGarantia())) {
            deposito.liberarFondos();
        }
        articulo.actualizarEstado(Articulo.DISPONIBLE);
        this.estadoActual = CANCELADA;
    }

    public String getIdTransaccion() { return idTransaccion; }
    public LocalDate getFechaInicio() { return fechaInicio; }
    public LocalDate getFechaFin() { return fechaFin; }
    public String getTipoTransaccion() { return tipoTransaccion; }
    public String getEstadoActual() { return estadoActual; }
    public double getMontoTotal() { return montoTotal; }
    public Estudiante getArrendatario() { return arrendatario; }
    public Articulo getArticulo() { return articulo; }
    public PuntoEntrega getPuntoEntrega() { return puntoEntrega; }
    public DepositoGarantia getDeposito() { return deposito; }

    @Override
    public String toString() {
        String infoGarantia = (deposito != null)
                ? String.format(" | Garantía %s: %s ($%.2f)", deposito.getIdGarantia(), deposito.getEstadoGarantia(), deposito.getMontoRetenido())
                : "";
        return String.format("[%s] %s | Artículo: %s (%s) | Arrendatario: %s | Monto: $%.2f | Estado: %s%s",
                idTransaccion, tipoTransaccion, articulo.getIdArticulo(), articulo.getTitulo(),
                arrendatario.getIdEstudiante(), montoTotal, estadoActual, infoGarantia);
    }
}