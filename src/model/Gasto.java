package model;

public class Gasto {
    private int id;
    private double valor;
    private String fecha;
    private String lugar;
    private String descripcion;
    private int categoriaId;
    private int usuarioId;
    private String categoriaNombre;

    public Gasto() {}

    public Gasto(int id, double valor, String fecha, String lugar,
                 String descripcion, int categoriaId, int usuarioId) {
        this.id = id;
        this.valor = valor;
        this.fecha = fecha;
        this.lugar = lugar;
        this.descripcion = descripcion;
        this.categoriaId = categoriaId;
        this.usuarioId = usuarioId;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public double getValor() { return valor; }
    public void setValor(double valor) { this.valor = valor; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }

    public String getLugar() { return lugar; }
    public void setLugar(String lugar) { this.lugar = lugar; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public int getCategoriaId() { return categoriaId; }
    public void setCategoriaId(int categoriaId) { this.categoriaId = categoriaId; }

    public int getUsuarioId() { return usuarioId; }
    public void setUsuarioId(int usuarioId) { this.usuarioId = usuarioId; }

    public String getCategoriaNombre() { return categoriaNombre; }
    public void setCategoriaNombre(String categoriaNombre) { this.categoriaNombre = categoriaNombre; }
}
