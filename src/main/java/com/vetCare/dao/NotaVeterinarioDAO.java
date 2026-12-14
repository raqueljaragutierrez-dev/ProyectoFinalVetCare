package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.NotaVeterinaria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;

public class NotaVeterinarioDAO {

    public boolean registrar(NotaVeterinaria nota) throws SQLException {
        String sqlNota = "INSERT INTO notas_veterinarias "
                + "(id_cita, id_veterinario, motivo_consulta, "
                + "diagnostico, tratamiento, observaciones) "
                + "SELECT c.id_cita, c.id_veterinario, ?, ?, ?, ? "
                + "FROM citas c "
                + "WHERE c.id_cita = ? "
                + "AND c.id_veterinario = ? "
                + "AND c.estado = 'En proceso' "
                + "AND NOT EXISTS ("
                + "SELECT 1 FROM notas_veterinarias n "
                + "WHERE n.id_cita = c.id_cita"
                + ")";
        String sqlFinalizar = "UPDATE citas "
                + "SET estado = 'Finalizada' "
                + "WHERE id_cita = ? "
                + "AND id_veterinario = ? "
                + "AND estado = 'En proceso' "
                + "AND EXISTS ("
                + "SELECT 1 FROM notas_veterinarias "
                + "WHERE id_cita = citas.id_cita"
                + ")";
        try (Connection conexion = Conexion.obtener()) {
            try {
                // INICIAR TRANSACCION
                conexion.setAutoCommit(false);
                // GUARDAR NOTA VETERINARIA
                try (PreparedStatement ps = conexion.prepareStatement(sqlNota)) {
                    ps.setString(1, nota.getMotivoConsulta());
                    ps.setString(2, nota.getDiagnostico());
                    ps.setString(3, nota.getTratamiento());
                    ps.setString(4, nota.getObservaciones());
                    ps.setInt(5, nota.getIdCita());
                    ps.setInt(6, nota.getIdVeterinario());
                    if (ps.executeUpdate() == 0) {
                        conexion.rollback();
                        return false;
                    }
                }
                // FINALIZAR CITA
                try (PreparedStatement ps = conexion.prepareStatement(sqlFinalizar)) {
                    ps.setInt(1, nota.getIdCita());
                    ps.setInt(2, nota.getIdVeterinario());

                    if (ps.executeUpdate() == 0) {
                        conexion.rollback();
                        return false;
                    }
                }
                // CONFIRMAR AMBAS OPERACIONES
                conexion.commit();
                return true;
            } catch (SQLException e) {
                conexion.rollback();
                throw e;
            }
        }
    }

    // CONSULTAR LA NOTA VETERINARIA DE UNA CITA
    public NotaVeterinaria buscarPorCita(int idCita)
            throws SQLException {
        NotaVeterinaria nota = null;
        String sql = "SELECT * FROM notas_veterinarias "
                + "WHERE id_cita = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nota = new NotaVeterinaria();
                    nota.setIdNota(rs.getInt("id_nota"));
                    nota.setIdCita(rs.getInt("id_cita"));
                    nota.setIdVeterinario(rs.getInt("id_veterinario"));
                    nota.setMotivoConsulta(rs.getString("motivo_consulta"));
                    nota.setDiagnostico(rs.getString("diagnostico"));
                    nota.setTratamiento(rs.getString("tratamiento"));
                    nota.setObservaciones(rs.getString("observaciones"));
                    Timestamp fecha = rs.getTimestamp("fecha_registro");
                    if (fecha != null) {
                        nota.setFechaRegistro(
                                fecha.toLocalDateTime());
                    }
                }
            }
        }
        return nota;
    }
    // CONSULTAR NOTA DE UNA CITA ASIGNADA AL VETERINARIO

    public NotaVeterinaria buscarPorCitaYVeterinario(
            int idCita, int idVeterinario) throws SQLException {
        NotaVeterinaria nota = null;
        String sql = "SELECT n.* "
                + "FROM notas_veterinarias n "
                + "INNER JOIN citas c ON n.id_cita = c.id_cita "
                + "WHERE n.id_cita = ? "
                + "AND c.id_veterinario = ? "
                + "AND c.estado = 'Finalizada'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    nota = new NotaVeterinaria();
                    nota.setIdNota(rs.getInt("id_nota"));
                    nota.setIdCita(rs.getInt("id_cita"));
                    nota.setIdVeterinario(rs.getInt("id_veterinario"));
                    nota.setMotivoConsulta(rs.getString("motivo_consulta"));
                    nota.setDiagnostico(rs.getString("diagnostico"));
                    nota.setTratamiento(rs.getString("tratamiento"));
                    nota.setObservaciones(rs.getString("observaciones"));
                    Timestamp fecha = rs.getTimestamp("fecha_registro");
                    if (fecha != null) {
                        nota.setFechaRegistro(fecha.toLocalDateTime());
                    }
                }
            }
        }
        return nota;
    }
}
