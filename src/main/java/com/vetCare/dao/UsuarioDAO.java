package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;

public class UsuarioDAO {
    // ID correspondiente al rol Cliente
    private static final int ID_ROL_CLIENTE = 3;

    // Comprueba si una identificacion ya existe
    public boolean existeIdentificacion(String identificacion) throws SQLException {

        String sql = "SELECT id_usuario FROM usuarios WHERE identificacion = ?";
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    // Comprueba si un correo ya existe
    public boolean existeCorreo(String correo) throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios WHERE correo = ?";
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    // Registra un nuevo cliente
    public boolean registrar(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios "
                + "(id_rol, nombre_completo, identificacion, correo, "
                + "telefono, contrasena, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        // Protege la contraseña antes de guardarla
        String contrasenaHash = BCrypt.hashpw(
                usuario.getContrasena(),
                BCrypt.gensalt()
        );
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, ID_ROL_CLIENTE);
            ps.setString(2, usuario.getNombreCompleto());
            ps.setString(3, usuario.getIdentificacion());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getTelefono());
            ps.setString(6, contrasenaHash);
            ps.setString(7, "Activo");
            return ps.executeUpdate() > 0;
        }
    }
    // Busca un usuario por su correo
    public Usuario buscarPorCorreo(String correo) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE correo = ?";
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();

                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setIdRol(rs.getInt("id_rol"));
                    usuario.setNombreCompleto(rs.getString("nombre_completo"));
                    usuario.setIdentificacion(rs.getString("identificacion"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setTelefono(rs.getString("telefono"));
                    usuario.setContrasena(rs.getString("contrasena"));
                    usuario.setEstado(rs.getString("estado"));
                    if (rs.getTimestamp("fecha_registro") != null) {
                        usuario.setFechaRegistro(
                                rs.getTimestamp("fecha_registro").toLocalDateTime()
                        );
                    }
                    return usuario;
                }
            }
        }

        return null;
    }
}
