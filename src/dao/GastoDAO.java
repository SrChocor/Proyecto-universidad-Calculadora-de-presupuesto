package dao;

import model.Gasto;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class GastoDAO {

    public boolean guardar(Gasto gasto) {
        String sql = "INSERT INTO gastos(valor, fecha, lugar, descripcion, categoria_id, usuario_id) VALUES(?,?,?,?,?,?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, gasto.getValor());
            ps.setString(2, gasto.getFecha());
            ps.setString(3, gasto.getLugar());
            ps.setString(4, gasto.getDescripcion());
            ps.setInt(5, gasto.getCategoriaId());
            ps.setInt(6, gasto.getUsuarioId());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al guardar gasto: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public List<Gasto> listarPorUsuario(int usuarioId) {
        List<Gasto> lista = new ArrayList<>();
        String sql = """
            SELECT g.*, c.nombre AS cat_nombre
            FROM gastos g
            JOIN categorias c ON g.categoria_id = c.id
            WHERE g.usuario_id = ?
            ORDER BY g.fecha DESC, g.id DESC
        """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Gasto g = new Gasto(
                        rs.getInt("id"), rs.getDouble("valor"), rs.getString("fecha"),
                        rs.getString("lugar"), rs.getString("descripcion"),
                        rs.getInt("categoria_id"), rs.getInt("usuario_id")
                    );
                    g.setCategoriaNombre(rs.getString("cat_nombre"));
                    lista.add(g);
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al listar gastos: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public List<Gasto> listarPorUsuarioYMes(int usuarioId, int anio, int mes) {
        List<Gasto> lista = new ArrayList<>();
        String mesStr = String.format("%04d-%02d", anio, mes);
        String sql = """
            SELECT g.*, c.nombre AS cat_nombre
            FROM gastos g
            JOIN categorias c ON g.categoria_id = c.id
            WHERE g.usuario_id = ? AND g.fecha LIKE ?
            ORDER BY g.fecha DESC, g.id DESC
        """;
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, mesStr + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Gasto g = new Gasto(
                        rs.getInt("id"), rs.getDouble("valor"), rs.getString("fecha"),
                        rs.getString("lugar"), rs.getString("descripcion"),
                        rs.getInt("categoria_id"), rs.getInt("usuario_id")
                    );
                    g.setCategoriaNombre(rs.getString("cat_nombre"));
                    lista.add(g);
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al listar gastos del mes: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public double sumarGastosHoy(int usuarioId, String hoy) {
        String sql = "SELECT COALESCE(SUM(valor),0) FROM gastos WHERE usuario_id = ? AND fecha = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, hoy);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al sumar gastos de hoy: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return 0;
    }

    public double sumarGastosPorCategoria(int usuarioId, int categoriaId, int anio, int mes) {
        String mesStr = String.format("%04d-%02d", anio, mes);
        String sql = "SELECT COALESCE(SUM(valor),0) FROM gastos WHERE usuario_id = ? AND categoria_id = ? AND fecha LIKE ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setInt(2, categoriaId);
            ps.setString(3, mesStr + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al sumar gastos por categoría: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return 0;
    }

    public double sumarGastosMes(int usuarioId, int anio, int mes) {
        String mesStr = String.format("%04d-%02d", anio, mes);
        String sql = "SELECT COALESCE(SUM(valor),0) FROM gastos WHERE usuario_id = ? AND fecha LIKE ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            ps.setString(2, mesStr + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getDouble(1);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al sumar gastos del mes: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return 0;
    }

    public boolean actualizarDescripcion(int id, String descripcion) {
        String sql = "UPDATE gastos SET descripcion = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, descripcion);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al actualizar gasto: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public boolean eliminar(int id) {
        String sql = "DELETE FROM gastos WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al eliminar gasto: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }
}
