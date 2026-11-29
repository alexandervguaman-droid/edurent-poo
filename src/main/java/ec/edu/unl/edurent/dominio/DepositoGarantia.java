package ec.edu.unl.edurent.dominio;

public class DepositoGarantia {
    public static final String PENDIENTE = "PENDIENTE";
    public static final String RETENIDO = "RETENIDO";
    public static final String LIBERADO = "LIBERADO";
    public static final String PENALIZADO = "PENALIZADO";

    private static int contadorGarantias = 0;

    private final String idGarantia;
    private double montoRetenido;
    private String estadoGarantia;
    private String motivoRetencion;

    DepositoGarantia(double monto) {
        if (monto <= 0) {
            throw new IllegalArgumentException("El monto de la garantía debe ser mayor que cero.");
        }
        contadorGarantias++;
        this.idGarantia = String.format("GAR-%03d", contadorGarantias);
        this.montoRetenido = monto;
        this.estadoGarantia = PENDIENTE;
        this.motivoRetencion = "Sin retención";
    }

    public boolean procesarRetencion() {
        if (!PENDIENTE.equals(estadoGarantia)) {
            return false;
        }
        this.estadoGarantia = RETENIDO;
        this.motivoRetencion = "Garantía activa por alquiler en curso";
        return true;
    }

    public void liberarFondos() {
        if (!RETENIDO.equals(estadoGarantia)) {
            throw new IllegalStateException("Solo se pueden liberar garantías en estado RETENIDO.");
        }
        this.estadoGarantia = LIBERADO;
        this.motivoRetencion = "Artículo devuelto sin novedades";
    }

    public void ejecutarPenalizacion(double montoPenalizacion) {
        if (montoPenalizacion <= 0 || montoPenalizacion > montoRetenido) {
            throw new IllegalArgumentException("La penalización debe ser positiva y no mayor al monto retenido (" + montoRetenido + ").");
        }
        this.montoRetenido -= montoPenalizacion;
        this.estadoGarantia = PENALIZADO;
        this.motivoRetencion = "Penalización aplicada por daños o retraso";
    }

    public String getIdGarantia() { return idGarantia; }
    public double getMontoRetenido() { return montoRetenido; }
    public String getEstadoGarantia() { return estadoGarantia; }
    public String getMotivoRetencion() { return motivoRetencion; }
}