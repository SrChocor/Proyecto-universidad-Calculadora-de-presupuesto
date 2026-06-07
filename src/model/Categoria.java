package model;

import java.awt.Color;

public class Categoria {
    private int id;
    private String nombre;
    private String colorHex;
    private double presupuestoPlaneado;
    private int usuarioId;

    public Categoria() {}

    public Categoria(int id, String nombre, String colorHex, double presupuestoPlaneado, int usuarioId) {
        this.id = id;
        this.nombre = nombre;
        this.colorHex = colorHex;
        this.presupuestoPlaneado = presupuestoPlaneado;
        this.usuarioId = usuarioId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getColorHex() { return colorHex; }
    public void setColorHex(String colorHex) { this.colorHex = colorHex; }

    public double getPresupuestoPlaneado() { return presupuestoPlaneado; }
    public void setPresupuestoPlaneado(double presupuestoPlaneado) { this.presupuestoPlaneado = presupuestoPlaneado; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public Color getColor() {
        try {
            return Color.decode("#" + colorHex);
        } catch (NumberFormatException e) {
            return Color.GRAY;
        }
    }

    @Override
    public String toString() { return nombre; }
}
