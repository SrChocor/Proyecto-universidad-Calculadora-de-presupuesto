package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexionDB {

    private static final String URL = "jdbc:sqlite:cartera_cangrejo.db";

    public static Connection getConnection() throws SQLException {
        Connection conn = DriverManager.getConnection(URL);
        try (Statement st = conn.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");
        }
        return conn;
    }

    public static void inicializar() {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.execute("""
                CREATE TABLE IF NOT EXISTS usuarios (
                    id       INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre   TEXT    NOT NULL UNIQUE COLLATE NOCASE,
                    password TEXT    NOT NULL
                )
            """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS categorias (
                    id                  INTEGER PRIMARY KEY AUTOINCREMENT,
                    nombre              TEXT    NOT NULL,
                    color_hex           TEXT    NOT NULL DEFAULT 'FF9900',
                    presupuesto_planeado REAL   NOT NULL DEFAULT 0,
                    usuario_id          INTEGER NOT NULL,
                    FOREIGN KEY (usuario_id) REFERENCES usuarios(id) ON DELETE CASCADE
                )
            """);
            st.execute("""
                CREATE TABLE IF NOT EXISTS gastos (
                    id           INTEGER PRIMARY KEY AUTOINCREMENT,
                    valor        REAL    NOT NULL,
                    fecha        TEXT    NOT NULL,
                    lugar        TEXT    NOT NULL DEFAULT '',
                    descripcion  TEXT    NOT NULL DEFAULT '',
                    categoria_id INTEGER NOT NULL,
                    usuario_id   INTEGER NOT NULL,
                    FOREIGN KEY (categoria_id) REFERENCES categorias(id) ON DELETE CASCADE,
                    FOREIGN KEY (usuario_id)   REFERENCES usuarios(id)   ON DELETE CASCADE
                )
            """);
        } catch (SQLException e) {
            javax.swing.JOptionPane.showMessageDialog(null,
                "Error al inicializar la base de datos: " + e.getMessage(),
                "Error", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
}
