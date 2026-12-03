package com.duoc.arriendobicicletas.model;

public class BicicletaRuta extends Bicicleta {
    private boolean esElectrica;
    private String tipoRuta;

    public BicicletaRuta(long id, boolean usada, String descripcion, int anioFabricacion, double precioDia, boolean esElectrica, String tipoRuta) {
        super(id, usada, descripcion, anioFabricacion, precioDia);
        this.setEsElectrica(esElectrica);
        this.setTipoRuta(tipoRuta);
    }

    public boolean isEsElectrica() {
        return esElectrica;
    }

    public void setEsElectrica(boolean esElectrica) {
        this.esElectrica = esElectrica;
    }

    public String getTipoRuta() {
        return tipoRuta;
    }

    public void setTipoRuta(String tipoRuta) {
        if (tipoRuta == null || (!tipoRuta.equals("Ruta") && !tipoRuta.equals("Gravel") && !tipoRuta.equals("Urbana"))) {
            throw new IllegalArgumentException("Tipo de ruta inválido. Debe ser Ruta, Gravel o Urbana.");
        }
        this.tipoRuta = tipoRuta;
    }

    @Override
    public String toString() {
        return "BicicletaRuta{" +
                "esElectrica=" + esElectrica +
                ", tipoRuta='" + tipoRuta + '\'' +
                "} " + super.toString();
    }
}