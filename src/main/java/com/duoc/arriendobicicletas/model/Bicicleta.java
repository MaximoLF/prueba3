package com.duoc.arriendobicicletas.model;

public abstract class Bicicleta {
    private long id;
    private boolean usada;
    private String descripcion;
    private int anioFabricacion;
    private double precioDia;

    public Bicicleta(long id, boolean usada, String descripcion, int anioFabricacion, double precioDia) {
        this.setId(id);
        this.setUsada(usada);
        this.setDescripcion(descripcion);
        this.setAnioFabricacion(anioFabricacion);
        this.setPrecioDia(precioDia);
    }

    public double getPrecioSemanal() {
        double total = this.precioDia * 7;
        if (this.usada) {
            total = total * 0.90;
        }
        return total;
    }

    public long getId() {
        return id;
    }

    public void setId(long id) {
        if (id < 0) {
            throw new IllegalArgumentException("El ID no puede ser negativo.");
        }
        this.id = id;
    }

    public boolean isUsada() {
        return usada;
    }

    public void setUsada(boolean usada) {
        this.usada = usada;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        if (descripcion == null || descripcion.trim().isEmpty()) {
            throw new IllegalArgumentException("La descripción no puede estar vacía.");
        }
        this.descripcion = descripcion.trim();
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public void setAnioFabricacion(int anioFabricacion) {
        if (anioFabricacion < 1950 || anioFabricacion > 2027) {
            throw new IllegalArgumentException("El año de fabricación debe estar entre 1950 y 2027.");
        }
        this.anioFabricacion = anioFabricacion;
    }

    public double getPrecioDia() {
        return precioDia;
    }

    public void setPrecioDia(double precioDia) {
        if (precioDia <= 0) {
            throw new IllegalArgumentException("El precio por día debe ser mayor a 0.");
        }
        this.precioDia = precioDia;
    }

    @Override
    public String toString() {
        return "Bicicleta{" +
                "id=" + id +
                ", usada=" + usada +
                ", descripcion='" + descripcion + '\'' +
                ", anioFabricacion=" + anioFabricacion +
                ", precioDia=" + precioDia +
                '}';
    }
}