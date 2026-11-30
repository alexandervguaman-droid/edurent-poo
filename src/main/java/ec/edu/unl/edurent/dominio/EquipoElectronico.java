package ec.edu.unl.edurent.dominio;

import ec.edu.unl.edurent.excepciones.ValidacionDominioException;

public class EquipoElectronico extends Articulo {
    public static final int VIDA_UTIL_MESES = 60;
    public static final double PORCENTAJE_GARANTIA_EQUIPO = 0.40;

    private String marca;
    private String modelo;
    private int tiempoUsoMeses;

    public EquipoElectronico(String titulo, String descripcion, double precioEstimado,
                             String marca, String modelo, int tiempoUsoMeses) {
        super(titulo, descripcion, precioEstimado);
        setMarca(marca);
        setModelo(modelo);
        setTiempoUsoMeses(tiempoUsoMeses);
    }

    public boolean verificarFuncionamiento() {
        return tiempoUsoMeses < VIDA_UTIL_MESES;
    }

    @Override
    public double calcularValorGarantia() {
        return precioEstimado * PORCENTAJE_GARANTIA_EQUIPO;
    }

    @Override
    public String mostrarDetalles() {
        return super.mostrarDetalles() + " | Equipo: " + marca + " " + modelo
                + " (" + tiempoUsoMeses + " meses de uso, funcional=" + verificarFuncionamiento() + ")";
    }

    public String getMarca() { return marca; }
    public String getModelo() { return modelo; }
    public int getTiempoUsoMeses() { return tiempoUsoMeses; }

    public void setMarca(String marca) {
        if (marca == null || marca.isBlank()) {
            throw new ValidacionDominioException("La marca del equipo no puede estar vacía.");
        }
        this.marca = marca.trim();
    }

    public void setModelo(String modelo) {
        if (modelo == null || modelo.isBlank()) {
            throw new ValidacionDominioException("El modelo del equipo no puede estar vacío.");
        }
        this.modelo = modelo.trim();
    }

    public void setTiempoUsoMeses(int tiempoUsoMeses) {
        if (tiempoUsoMeses < 0) {
            throw new ValidacionDominioException("El tiempo de uso no puede ser negativo. Valor recibido: " + tiempoUsoMeses);
        }
        this.tiempoUsoMeses = tiempoUsoMeses;
    }
}