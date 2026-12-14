package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Notificacion;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class NotificacionDAO {

    // REGISTRAR UNA NOTIFICACION
    public boolean registrar(Notificacion notificacion)
            throws SQLException {
        String sql = "INSERT INTO notificaciones "
                + "(id_usuario, titulo, mensaje) "
                + "VALUES (?, ?, ?)";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, notificacion.getIdUsuario());
            ps.setString(2, notificacion.getTitulo());
            ps.setString(3, notificacion.getMensaje());
            return ps.executeUpdate() > 0;
        }
    }

    // LISTAR LAS NOTIFICACIONES DE UN USUARIO
    public List<Notificacion> listarPorUsuario(int idUsuario)
            throws SQLException {
        List<Notificacion> notificaciones = new ArrayList<>();
        String sql = "SELECT * FROM notificaciones "
                + "WHERE id_usuario = ? "
                + "ORDER BY fecha_creacion DESC";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Notificacion notificacion = new Notificacion();
                    notificacion.setIdNotificacion(rs.getInt("id_notificacion"));
                    notificacion.setIdUsuario(rs.getInt("id_usuario"));
                    notificacion.setTitulo(rs.getString("titulo"));
                    notificacion.setMensaje(rs.getString("mensaje"));
                    notificacion.setLeida(rs.getBoolean("leida"));
                    notificacion.setFechaCreacion(rs.getTimestamp("fecha_creacion").toLocalDateTime());

                    notificaciones.add(notificacion);
                }
            }
        }
        return notificaciones;
    }

    // CONTAR LAS NOTIFICACIONES NO LEIDAS
    public int contarNoLeidas(int idUsuario)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM notificaciones "
                + "WHERE id_usuario = ? AND leida = 0";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        }
        return 0;
    }

    // MARCAR UNA NOTIFICACION COMO LEIDA
    public boolean marcarComoLeida(int idNotificacion, int idUsuario)
            throws SQLException {
        String sql = "UPDATE notificaciones SET leida = 1 "//ACTUALIZA EL CAMPO LEIDA A 1
                + "WHERE id_notificacion = ? AND id_usuario = ?";//IDENTIFICA LA NOTIFICACION POR SU ID
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idNotificacion);
            ps.setInt(2, idUsuario);
            return ps.executeUpdate() > 0;
        }
    }
    // MARCAR TODAS LAS NOTIFICACIONES COMO LEIDAS
    public boolean marcarTodasComoLeidas(int idUsuario)
            throws SQLException {
        String sql = "UPDATE notificaciones SET leida = 1 "
                + "WHERE id_usuario = ? AND leida = 0";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idUsuario);
            ps.executeUpdate();
            return true;
        }
    }
}
