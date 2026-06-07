package dao;

import model.Categoria;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    private static final String[] COLORES_CUSTOM = {
        "FF3333", "FFD700", "00CCAA", "FF66B2"
    };

    public List<Categoria> listarPorUsuario(int usuarioId) {
        List<Categoria> lista = new ArrayList<>();
        String sql = "SELECT * FROM categorias WHERE usuario_id = ? ORDER BY id";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    lista.add(new Categoria(
                        rs.getInt("id"),
                        rs.getString("nombre"),
                        rs.getString("color_hex"),
                        rs.getDouble("presupuesto_planeado"),
                        rs.getInt("usuario_id")
                    ));
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al listar categorías: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return lista;
    }

    public Categoria crear(String nombre, int usuarioId) {
        List<Categoria> actuales = listarPorUsuario(usuarioId);
        if (actuales.size() >= 8) return null;

        int colorIndex = actuales.size() - 4;
        if (colorIndex < 0) colorIndex = 0;
        if (colorIndex >= COLORES_CUSTOM.length) colorIndex = COLORES_CUSTOM.length - 1;
        String colorHex = COLORES_CUSTOM[colorIndex];

        String sql = "INSERT INTO categorias(nombre, color_hex, presupuesto_planeado, usuario_id) VALUES(?,?,0,?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, colorHex);
            ps.setInt(3, usuarioId);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Categoria(keys.getInt(1), nombre.trim(), colorHex, 0, usuarioId);
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al crear categoría: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public boolean actualizar(int id, String nuevoNombre, double nuevoPresupuesto) {
        String sql = "UPDATE categorias SET nombre = ?, presupuesto_planeado = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre.trim());
            ps.setDouble(2, nuevoPresupuesto);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al actualizar categoría: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public boolean actualizarPresupuesto(int id, double presupuesto) {
        String sql = "UPDATE categorias SET presupuesto_planeado = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDouble(1, presupuesto);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al actualizar presupuesto: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public boolean renombrar(int id, String nuevoNombre) {
        String sql = "UPDATE categorias SET nombre = ? WHERE id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nuevoNombre.trim());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al renombrar categoría: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public int contarPorUsuario(int usuarioId) {
        String sql = "SELECT COUNT(*) FROM categorias WHERE usuario_id = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, usuarioId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al contar categorías: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return 0;
    }
}
