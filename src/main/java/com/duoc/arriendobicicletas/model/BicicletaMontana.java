package com.duoc.arriendobicicletas.model;

public class BicicletaMontana extends Bicicleta {
    private boolean tieneSuspension;
    private String tipoMontana;

    public BicicletaMontana(long id, boolean usada, String descripcion, int anioFabricacion, double precioDia, boolean tieneSuspension, String tipoMontana) {
        super(id, usada, descripcion, anioFabricacion, precioDia);
        this.setTieneSuspension(tieneSuspension);
        this.setTipoMontana(tipoMontana);
    }

    public boolean isTieneSuspension() {
        return tieneSuspension;
    }

    public void setTieneSuspension(boolean tieneSuspension) {
        this.tieneSuspension = tieneSuspension;
    }

    public String getTipoMontana() {
        return tipoMontana;
    }

    public void setTipoMontana(String tipoMontana) {
        if (tipoMontana == null || (!tipoMontana.equals("Cross Country") && !tipoMontana.equals("Enduro") && !tipoMontana.equals("Downhill"))) {
            throw new IllegalArgumentException("Tipo de montaña inválido. Debe ser Cross Country, Enduro o Downhill.");
        }
        this.tipoMontana = tipoMontana;
    }

    @Override
    public String toString() {
        return "BicicletaMontana{" +
                "tieneSuspension=" + tieneSuspension +
                ", tipoMontana='" + tipoMontana + '\'' +
                "} " + super.toString();
    }
}