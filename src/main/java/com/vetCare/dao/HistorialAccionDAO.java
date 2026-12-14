package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.HistorialAccion;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class HistorialAccionDAO {
    // REGISTRAR UNA ACCION EN EL HISTORIAL

    public boolean registrar(HistorialAccion historial) throws SQLException {
        String sql = "INSERT INTO historial_acciones "
                + "(id_usuario, tipo_accion, descripcion) "
                + "VALUES (?, ?, ?)";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, historial.getIdUsuario());
            ps.setString(2, historial.getTipoAccion());
            ps.setString(3, historial.getDescripcion());

            return ps.executeUpdate() > 0;
        }
    }
    // LISTAR TODAS LAS ACCIONES DEL SISTEMA
    public List<HistorialAccion> listarTodos() throws SQLException {
        List<HistorialAccion> lista = new ArrayList<>();
        String sql = "SELECT h.id_historial, h.id_usuario, "
                + "u.nombre_completo, h.tipo_accion, "
                + "h.descripcion, h.fecha_accion "
                + "FROM historial_acciones h "
                + "INNER JOIN usuarios u ON h.id_usuario = u.id_usuario "
                + "ORDER BY h.fecha_accion DESC";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                HistorialAccion historial = new HistorialAccion();
                historial.setIdHistorial(rs.getInt("id_historial"));
                historial.setIdUsuario(rs.getInt("id_usuario"));
                historial.setNombreUsuario(rs.getString("nombre_completo"));
                historial.setTipoAccion(rs.getString("tipo_accion"));
                historial.setDescripcion(rs.getString("descripcion"));
                historial.setFechaAccion(
                        rs.getTimestamp("fecha_accion").toLocalDateTime()
                );
                lista.add(historial);
            }
        }
        return lista;
    }
}
