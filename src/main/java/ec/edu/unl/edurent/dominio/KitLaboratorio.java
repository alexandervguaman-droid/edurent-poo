package ec.edu.unl.edurent.dominio;

import ec.edu.unl.edurent.excepciones.ValidacionDominioException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class KitLaboratorio extends Articulo {
    public static final double PORCENTAJE_GARANTIA_KIT = 0.35;

    private final List<String> listaComponentes;
    private String nivelDesgaste;
    private int componentesEsperados;

    public KitLaboratorio(String titulo, String descripcion, double precioEstimado,
                          int componentesEsperados, String nivelDesgaste) {
        super(titulo, descripcion, precioEstimado);
        if (componentesEsperados <= 0) {
            throw new ValidacionDominioException("El kit debe tener al menos un componente esperado.");
        }
        this.componentesEsperados = componentesEsperados;
        this.listaComponentes = new ArrayList<>();
        setNivelDesgaste(nivelDesgaste);
    }

    public void agregarComponente(String componente) {
        if (componente == null || componente.isBlank()) {
            throw new ValidacionDominioException("El nombre del componente no puede estar vacío.");
        }
        listaComponentes.add(componente.trim());
    }

    public boolean verificarComponentesCompletos() {
        return listaComponentes.size() >= componentesEsperados;
    }

    @Override
    public double calcularValorGarantia() {
        return precioEstimado * PORCENTAJE_GARANTIA_KIT;
    }

    @Override
    public String mostrarDetalles() {
        return super.mostrarDetalles() + " | Kit: " + listaComponentes.size() + "/" + componentesEsperados
                + " componentes (completo=" + verificarComponentesCompletos() + "), desgaste " + nivelDesgaste;
    }

    public List<String> getListaComponentes() {
        return Collections.unmodifiableList(listaComponentes);
    }

    public String getNivelDesgaste() { return nivelDesgaste; }
    public int getComponentesEsperados() { return componentesEsperados; }

    public void setNivelDesgaste(String nivelDesgaste) {
        if (nivelDesgaste == null || nivelDesgaste.isBlank()) {
            throw new ValidacionDominioException("El nivel de desgaste no puede estar vacío.");
        }
        this.nivelDesgaste = nivelDesgaste.trim().toUpperCase();
    }
}