package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Disponibilidad;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Time;

public class DisponibilidadDAO {

    // CONSULTAR LOS HORARIOS DE UN VETERINARIO PARA UN DIA
    public List<Disponibilidad> listarPorVeterinarioYDia(int idVeterinario, String diaSemana) throws SQLException {
        List<Disponibilidad> horarios = new ArrayList<>();
        String sql = "SELECT * FROM disponibilidad "
                + "WHERE id_veterinario = ? "
                + "AND dia_semana = ? "
                + "AND estado = 'Activo'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            ps.setString(2, diaSemana);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Disponibilidad disponibilidad = new Disponibilidad();
                    disponibilidad.setIdDisponibilidad(rs.getInt("id_disponibilidad"));
                    disponibilidad.setIdVeterinario(rs.getInt("id_veterinario"));
                    disponibilidad.setDiaSemana(rs.getString("dia_semana"));
                    disponibilidad.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    disponibilidad.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    disponibilidad.setEstado(rs.getString("estado"));
                    horarios.add(disponibilidad);
                }
            }
        }
        return horarios;
    }

    //CONSULTAR TODOS LOS HORARIOS
    public List<Disponibilidad> listarTodos() throws SQLException {
        List<Disponibilidad> horarios = new ArrayList<>();
        String sql = "SELECT d.*, u.nombre_completo "
                + "FROM disponibilidad d "
                + "INNER JOIN usuarios u ON d.id_veterinario = u.id_usuario "
                + "ORDER BY u.nombre_completo, "
                + "FIELD(d.dia_semana, 'Lunes', 'Martes', 'Miercoles', "
                + "'Jueves', 'Viernes', 'Sabado', 'Domingo')";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Disponibilidad disponibilidad = new Disponibilidad();
                disponibilidad.setIdDisponibilidad(rs.getInt("id_disponibilidad"));
                disponibilidad.setIdVeterinario(rs.getInt("id_veterinario"));
                disponibilidad.setNombreVeterinario(rs.getString("nombre_completo"));
                disponibilidad.setDiaSemana(rs.getString("dia_semana"));
                disponibilidad.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                disponibilidad.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                disponibilidad.setEstado(rs.getString("estado"));

                horarios.add(disponibilidad);
            }
        }
        return horarios;
    }

    //CONSULTAR HORARIOS DE UN VETERINARIO
    public List<Disponibilidad> listarPorVeterinario(int idVeterinario)
            throws SQLException {
        List<Disponibilidad> horarios = new ArrayList<>();
        String sql = "SELECT * FROM disponibilidad "
                + "WHERE id_veterinario = ? "
                + "ORDER BY FIELD(dia_semana, 'Lunes', 'Martes', "
                + "'Miercoles', 'Jueves', 'Viernes', 'Sabado', 'Domingo')";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Disponibilidad disponibilidad = new Disponibilidad();
                    disponibilidad.setIdDisponibilidad(rs.getInt("id_disponibilidad"));
                    disponibilidad.setIdVeterinario(rs.getInt("id_veterinario"));
                    disponibilidad.setDiaSemana(rs.getString("dia_semana"));
                    disponibilidad.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    disponibilidad.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    disponibilidad.setEstado(rs.getString("estado"));
                    horarios.add(disponibilidad);
                }
            }
        }
        return horarios;
    }

    // REGISTRAR UN HORARIO DE DISPONIBILIDAD
    public boolean registrar(Disponibilidad disponibilidad)
            throws SQLException {
        String sql = "INSERT INTO disponibilidad "
                + "(id_veterinario, dia_semana, hora_inicio, hora_fin, estado) "
                + "VALUES (?, ?, ?, ?, 'Activo')";

        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, disponibilidad.getIdVeterinario());
            ps.setString(2, disponibilidad.getDiaSemana());
            ps.setTime(3, Time.valueOf(disponibilidad.getHoraInicio()));
            ps.setTime(4, Time.valueOf(disponibilidad.getHoraFin()));
            return ps.executeUpdate() > 0;
        }
    }

    // COMPROBAR SI YA EXISTE UN HORARIO PARA ESE DIA
    public boolean existeHorario(int idVeterinario, String diaSemana)
            throws SQLException {
        String sql = "SELECT id_disponibilidad FROM disponibilidad "
                + "WHERE id_veterinario = ? AND dia_semana = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            ps.setString(2, diaSemana);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // MODIFICAR UN HORARIO DE DISPONIBILIDAD
    public boolean actualizar(Disponibilidad disponibilidad)
            throws SQLException {
        String sql = "UPDATE disponibilidad SET "
                + "dia_semana = ?, hora_inicio = ?, hora_fin = ? "
                + "WHERE id_disponibilidad = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, disponibilidad.getDiaSemana());
            ps.setTime(2, Time.valueOf(disponibilidad.getHoraInicio()));
            ps.setTime(3, Time.valueOf(disponibilidad.getHoraFin()));
            ps.setInt(4, disponibilidad.getIdDisponibilidad());
            return ps.executeUpdate() > 0;
        }
    }

    // ACTIVAR O DESACTIVAR UN HORARIO DE DISPONIBILIDAD
    public boolean cambiarEstado(int idDisponibilidad, String estado)
            throws SQLException {
        String sql = "UPDATE disponibilidad SET estado = ? "
                + "WHERE id_disponibilidad = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, estado);
            ps.setInt(2, idDisponibilidad);
            return ps.executeUpdate() > 0;
        }
    }

    // BUSCAR UN HORARIO POR SU ID
    public Disponibilidad buscarPorId(int idDisponibilidad)
            throws SQLException {
        String sql = "SELECT d.*, u.nombre_completo "
                + "FROM disponibilidad d "
                + "INNER JOIN usuarios u ON d.id_veterinario = u.id_usuario "
                + "WHERE d.id_disponibilidad = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idDisponibilidad);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Disponibilidad disponibilidad = new Disponibilidad();
                    disponibilidad.setIdDisponibilidad(rs.getInt("id_disponibilidad"));
                    disponibilidad.setIdVeterinario(rs.getInt("id_veterinario"));
                    disponibilidad.setNombreVeterinario(rs.getString("nombre_completo"));
                    disponibilidad.setDiaSemana(rs.getString("dia_semana"));
                    disponibilidad.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    disponibilidad.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    disponibilidad.setEstado(rs.getString("estado"));
                    return disponibilidad;
                }
            }
        }
        return null;
    }

    // COMPROBAR SI EL VETERINARIO EXISTE Y ESTA ACTIVO
    public boolean esVeterinarioActivo(int idVeterinario)
            throws SQLException {
        String sql = "SELECT id_usuario FROM usuarios "
                + "WHERE id_usuario = ? "
                + "AND id_rol = 2 "
                + "AND estado = 'Activo'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    // COMPROBAR SI OTRO HORARIO YA UTILIZA ESE DIA
    public boolean existeHorarioOtro(int idVeterinario, String diaSemana,
            int idDisponibilidad) throws SQLException {
        String sql = "SELECT id_disponibilidad FROM disponibilidad "
                + "WHERE id_veterinario = ? "
                + "AND dia_semana = ? "
                + "AND id_disponibilidad != ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            ps.setString(2, diaSemana);
            ps.setInt(3, idDisponibilidad);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
