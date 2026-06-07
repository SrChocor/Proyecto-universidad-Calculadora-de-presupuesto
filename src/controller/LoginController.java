package controller;

import dao.UsuarioDAO;
import model.Usuario;

public class LoginController {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario iniciarSesion(String nombre, String password) {
        if (nombre == null || nombre.isBlank()) return null;
        if (password == null || password.isBlank()) return null;
        return usuarioDAO.buscarPorNombreYPassword(nombre, password);
    }

    public Usuario crearUsuario(String nombre, String password) {
        if (nombre == null || nombre.isBlank()) return null;
        if (password == null || password.isBlank()) return null;
        if (usuarioDAO.existeNombre(nombre)) return null;
        return usuarioDAO.crear(nombre, password);
    }

    public boolean existeUsuario(String nombre) {
        if (nombre == null || nombre.isBlank()) return false;
        return usuarioDAO.existeNombre(nombre);
    }
}
