package com.duoc.arriendobicicletas.model;

public class BicicletaElectrica extends Bicicleta {
    private String tipoMotor;
    private boolean incluyeCargador;
    private int autonomiaKm;
    private double capacidadBateriaWh;

    public BicicletaElectrica(long id, boolean usada, String descripcion, int anioFabricacion, double precioDia,
                              String tipoMotor, boolean incluyeCargador, int autonomiaKm, double capacidadBateriaWh) {
        super(id, usada, descripcion, anioFabricacion, precioDia);
        this.setTipoMotor(tipoMotor);
        this.setIncluyeCargador(incluyeCargador);
        this.setAutonomiaKm(autonomiaKm);
        this.setCapacidadBateriaWh(capacidadBateriaWh);
    }

    public String getTipoMotor() {
        return tipoMotor;
    }

    public void setTipoMotor(String tipoMotor) {
        if (tipoMotor == null || (!tipoMotor.equals("Central") && !tipoMotor.equals("Trasero"))) {
            throw new IllegalArgumentException("El tipo de motor debe ser 'Central' o 'Trasero'.");
        }
        this.tipoMotor = tipoMotor;
    }

    public boolean isIncluyeCargador() {
        return incluyeCargador;
    }

    public void setIncluyeCargador(boolean incluyeCargador) {
        this.incluyeCargador = incluyeCargador;
    }

    public int getAutonomiaKm() {
        return autonomiaKm;
    }

    public void setAutonomiaKm(int autonomiaKm) {
        if (autonomiaKm <= 0 || autonomiaKm > 300) {
            throw new IllegalArgumentException("La autonomía debe estar entre 1 y 300 km.");
        }
        this.autonomiaKm = autonomiaKm;
    }

    public double getCapacidadBateriaWh() {
        return capacidadBateriaWh;
    }

    public void setCapacidadBateriaWh(double capacidadBateriaWh) {
        if (capacidadBateriaWh <= 0 || capacidadBateriaWh > 2000) {
            throw new IllegalArgumentException("La capacidad de batería debe ser mayor a 0 y hasta 2000 Wh.");
        }
        this.capacidadBateriaWh = capacidadBateriaWh;
    }

    @Override
    public String toString() {
        return "BicicletaElectrica{" +
                "tipoMotor='" + tipoMotor + '\'' +
                ", incluyeCargador=" + incluyeCargador +
                ", autonomiaKm=" + autonomiaKm +
                ", capacidadBateriaWh=" + capacidadBateriaWh +
                "} " + super.toString();
    }
}