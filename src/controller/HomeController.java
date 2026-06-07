package controller;

import dao.CategoriaDAO;
import dao.GastoDAO;
import model.Categoria;
import model.Gasto;
import model.Usuario;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

public class HomeController {

    private final CategoriaDAO categoriaDAO = new CategoriaDAO();
    private final GastoDAO gastoDAO = new GastoDAO();

    public List<Categoria> obtenerCategorias(int usuarioId) {
        return categoriaDAO.listarPorUsuario(usuarioId);
    }

    public Categoria crearCategoria(String nombre, int usuarioId) {
        if (nombre == null || nombre.isBlank()) return null;
        if (categoriaDAO.contarPorUsuario(usuarioId) >= 8) return null;
        return categoriaDAO.crear(nombre, usuarioId);
    }

    public boolean renombrarCategoria(int categoriaId, String nuevoNombre) {
        if (nuevoNombre == null || nuevoNombre.isBlank()) return false;
        return categoriaDAO.renombrar(categoriaId, nuevoNombre);
    }

    public boolean actualizarPresupuesto(int categoriaId, double presupuesto) {
        return categoriaDAO.actualizarPresupuesto(categoriaId, presupuesto);
    }

    public int contarCategorias(int usuarioId) {
        return categoriaDAO.contarPorUsuario(usuarioId);
    }

    public boolean guardarGasto(double valor, String fecha, String lugar,
                                String descripcion, int categoriaId, int usuarioId) {
        if (valor <= 0) return false;
        if (fecha == null || fecha.isBlank()) return false;
        Gasto g = new Gasto(0, valor, fecha, lugar, descripcion, categoriaId, usuarioId);
        return gastoDAO.guardar(g);
    }

    public List<Gasto> obtenerHistorial(int usuarioId) {
        return gastoDAO.listarPorUsuario(usuarioId);
    }

    public List<Gasto> obtenerHistorialMes(int usuarioId, int anio, int mes) {
        return gastoDAO.listarPorUsuarioYMes(usuarioId, anio, mes);
    }

    public boolean actualizarDescripcionGasto(int gastoId, String descripcion) {
        return gastoDAO.actualizarDescripcion(gastoId, descripcion);
    }

    public boolean eliminarGasto(int gastoId) {
        return gastoDAO.eliminar(gastoId);
    }

    public double calcularGastoHoy(int usuarioId) {
        String hoy = LocalDate.now().toString();
        return gastoDAO.sumarGastosHoy(usuarioId, hoy);
    }

    public double calcularGastosMes(int usuarioId) {
        LocalDate hoy = LocalDate.now();
        return gastoDAO.sumarGastosMes(usuarioId, hoy.getYear(), hoy.getMonthValue());
    }

    public double calcularGastosPorCategoria(int usuarioId, int categoriaId) {
        LocalDate hoy = LocalDate.now();
        return gastoDAO.sumarGastosPorCategoria(usuarioId, categoriaId, hoy.getYear(), hoy.getMonthValue());
    }

    public double calcularTotalPresupuesto(List<Categoria> categorias) {
        return categorias.stream().mapToDouble(Categoria::getPresupuestoPlaneado).sum();
    }

    public double calcularSaldoActual(List<Categoria> categorias, int usuarioId) {
        double total = calcularTotalPresupuesto(categorias);
        double gastado = calcularGastosMes(usuarioId);
        return total - gastado;
    }

    public double calcularDisponibleDiario(List<Categoria> categorias, int usuarioId) {
        double saldo = calcularSaldoActual(categorias, usuarioId);
        LocalDate hoy = LocalDate.now();
        YearMonth ym = YearMonth.of(hoy.getYear(), hoy.getMonth());
        int diasRestantes = ym.lengthOfMonth() - hoy.getDayOfMonth() + 1;
        if (diasRestantes <= 0) return saldo;
        return saldo / diasRestantes;
    }

    public int calcularPorcentajeRestante(List<Categoria> categorias, int usuarioId) {
        double total = calcularTotalPresupuesto(categorias);
        if (total <= 0) return 100;
        double saldo = calcularSaldoActual(categorias, usuarioId);
        int pct = (int) Math.round((saldo / total) * 100);
        return Math.max(0, Math.min(100, pct));
    }

    public int calcularPorcentajeGastadoCategoria(Categoria cat, int usuarioId) {
        if (cat.getPresupuestoPlaneado() <= 0) return 0;
        double gastado = calcularGastosPorCategoria(usuarioId, cat.getId());
        int pct = (int) Math.round((gastado / cat.getPresupuestoPlaneado()) * 100);
        return Math.max(0, Math.min(100, pct));
    }
}
