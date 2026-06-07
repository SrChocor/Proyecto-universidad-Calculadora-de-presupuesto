package dao;

import model.Usuario;
import java.sql.*;

public class UsuarioDAO {

    public Usuario buscarPorNombreYPassword(String nombre, String password) {
        String sql = "SELECT * FROM usuarios WHERE nombre = ? COLLATE NOCASE AND password = ?";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, password);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Usuario(rs.getInt("id"), rs.getString("nombre"), rs.getString("password"));
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al buscar usuario: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    public boolean existeNombre(String nombre) {
        String sql = "SELECT COUNT(*) FROM usuarios WHERE nombre = ? COLLATE NOCASE";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nombre.trim());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al verificar usuario: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return false;
    }

    public Usuario crear(String nombre, String password) {
        String sql = "INSERT INTO usuarios(nombre, password) VALUES(?,?)";
        try (Connection conn = ConexionDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, nombre.trim());
            ps.setString(2, password);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    Usuario u = new Usuario(keys.getInt(1), nombre.trim(), password);
                    crearCategoriasPorDefecto(conn, u.getId());
                    return u;
                }
            }
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al crear usuario: " + e.getMessage(),
                "Error BD", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        return null;
    }

    private void crearCategoriasPorDefecto(Connection conn, int usuarioId) throws SQLException {
        String[][] defaults = {
            {"Comida",      "FF9900"},
            {"Transporte",  "00CC33"},
            {"Ocio",        "CC00FF"},
            {"Salud",       "0099FF"}
        };
        String sql = "INSERT INTO categorias(nombre, color_hex, presupuesto_planeado, usuario_id) VALUES(?,?,0,?)";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (String[] cat : defaults) {
                ps.setString(1, cat[0]);
                ps.setString(2, cat[1]);
                ps.setInt(3, usuarioId);
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }
}
