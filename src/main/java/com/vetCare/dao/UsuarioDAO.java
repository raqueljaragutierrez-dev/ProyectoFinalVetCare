package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import org.mindrot.jbcrypt.BCrypt;
import java.util.ArrayList;
import java.util.List;

public class UsuarioDAO {

    // Comprueba si una identificacion ya existe
    public boolean existeIdentificacion(String identificacion) throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios WHERE identificacion = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, identificacion);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    // Comprueba si un correo ya existe
    public boolean existeCorreo(String correo) throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios WHERE correo = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
    // COMPROBAR SI EL CORREO PERTENECE A OTRO USUARIO
    public boolean existeCorreoOtroUsuario(String correo, int idUsuario) 
            throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios "
                + "WHERE correo = ? AND id_usuario <> ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, correo);
            ps.setInt(2, idUsuario);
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
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, 3);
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
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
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
    // LISTAR LOS VETERINARIOS ACTIVOS
    public List<Usuario> listarVeterinarios() throws SQLException {
        List<Usuario> veterinarios = new ArrayList<>();
        String sql = "SELECT id_usuario, nombre_completo, correo "
                + "FROM usuarios "
                + "WHERE id_rol = 2 AND estado = 'Activo' "
                + "ORDER BY nombre_completo";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario veterinario = new Usuario();
                veterinario.setIdUsuario(rs.getInt("id_usuario"));
                veterinario.setNombreCompleto(
                        rs.getString("nombre_completo")
                );
                veterinario.setCorreo(rs.getString("correo"));
                veterinarios.add(veterinario);
            }
        }
        return veterinarios;
    }

    // BUSCAR UN USUARIO POR SU IDENTIFICADOR
    public Usuario buscarPorId(int idUsuario) throws SQLException {
        String sql = "SELECT * FROM usuarios WHERE id_usuario = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Usuario usuario = new Usuario();
                    usuario.setIdUsuario(rs.getInt("id_usuario"));
                    usuario.setIdRol(rs.getInt("id_rol"));
                    usuario.setNombreCompleto(rs.getString("nombre_completo"));
                    usuario.setIdentificacion(rs.getString("identificacion"));
                    usuario.setCorreo(rs.getString("correo"));
                    usuario.setTelefono(rs.getString("telefono"));
                    usuario.setEstado(rs.getString("estado"));
                    return usuario;
                }
            }
        }
        return null;
    }

    // LISTAR TODOS LOS USUARIOS
    public List<Usuario> listarTodos() throws SQLException {
        List<Usuario> usuarios = new ArrayList<>();
        String sql = "SELECT id_usuario, id_rol, nombre_completo, "
                + "identificacion, correo, telefono, estado, fecha_registro "
                + "FROM usuarios "
                + "ORDER BY nombre_completo";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Usuario usuario = new Usuario();
                usuario.setIdUsuario(rs.getInt("id_usuario"));
                usuario.setIdRol(rs.getInt("id_rol"));
                usuario.setNombreCompleto(rs.getString("nombre_completo"));
                usuario.setIdentificacion(rs.getString("identificacion"));
                usuario.setCorreo(rs.getString("correo"));
                usuario.setTelefono(rs.getString("telefono"));
                usuario.setEstado(rs.getString("estado"));
                if (rs.getTimestamp("fecha_registro") != null) {
                    usuario.setFechaRegistro(
                            rs.getTimestamp("fecha_registro").toLocalDateTime()
                    );
                }
                usuarios.add(usuario);
            }
        }
        return usuarios;
    }

    // REGISTRAR UN NUEVO VETERINARIO
    public boolean registrarVeterinario(Usuario usuario) throws SQLException {
        String sql = "INSERT INTO usuarios "
                + "(id_rol, nombre_completo, identificacion, correo, "
                + "telefono, contrasena, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        // Proteger la contraseña antes de guardarla
        String contrasenaHash = BCrypt.hashpw(
                usuario.getContrasena(),
                BCrypt.gensalt()
        );
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            // El rol 2 corresponde al veterinario
            ps.setInt(1, 2);
            ps.setString(2, usuario.getNombreCompleto());
            ps.setString(3, usuario.getIdentificacion());
            ps.setString(4, usuario.getCorreo());
            ps.setString(5, usuario.getTelefono());
            ps.setString(6, contrasenaHash);
            ps.setString(7, "Activo");
            return ps.executeUpdate() > 0;
        }
    }

    // ACTUALIZAR LOS DATOS DE UN VETERINARIO
    public boolean actualizarVeterinario(Usuario usuario) throws SQLException {
        String sql = "UPDATE usuarios SET "
                + "nombre_completo = ?, correo = ?, "
                + "telefono = ?, estado = ? "
                + "WHERE id_usuario = ? AND id_rol = 2";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, usuario.getNombreCompleto());
            ps.setString(2, usuario.getCorreo());
            ps.setString(3, usuario.getTelefono());
            ps.setString(4, usuario.getEstado());
            ps.setInt(5, usuario.getIdUsuario());
            return ps.executeUpdate() > 0;
        }
    }

    // ACTUALIZAR EL ESTADO DE UN CLIENTE
    public boolean actualizarEstadoCliente(int idUsuario, String estado)
            throws SQLException {
        String sql = "UPDATE usuarios SET estado = ? "
                + "WHERE id_usuario = ? AND id_rol = 3";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }

    // ACTUALIZAR EL ESTADO DE UN VETERINARIO
    public boolean actualizarEstadoVeterinario(int idUsuario, String estado)
            throws SQLException {
        String sql = "UPDATE usuarios SET estado = ? "
                + "WHERE id_usuario = ? AND id_rol = 2";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }
}
