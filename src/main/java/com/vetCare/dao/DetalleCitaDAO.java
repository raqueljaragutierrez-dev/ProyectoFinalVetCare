package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.DetalleCita;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class DetalleCitaDAO {

    // CONSULTAR LOS SERVICIOS REGISTRADOS EN UNA CITA
    public List<DetalleCita> listarPorCita(int idCita)
            throws SQLException {
        List<DetalleCita> detalles = new ArrayList<>();
        String sql = "SELECT d.*, s.nombre AS nombre_servicio "
                + "FROM detalle_cita d "
                + "INNER JOIN servicios s ON d.id_servicio = s.id_servicio "
                + "WHERE d.id_cita = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DetalleCita detalle = new DetalleCita();
                    detalle.setIdDetalle(rs.getInt("id_detalle"));
                    detalle.setIdCita(rs.getInt("id_cita"));
                    detalle.setIdServicio(rs.getInt("id_servicio"));
                    detalle.setNombreServicio(rs.getString("nombre_servicio"));
                    detalle.setCantidad(rs.getInt("cantidad"));
                    detalle.setPrecioUnitario(
                            rs.getBigDecimal("precio_unitario"));
                    detalle.setDuracionMinutos(
                            rs.getInt("duracion_minutos"));
                    detalles.add(detalle);
                }
            }
        }
        return detalles;
    }
}
