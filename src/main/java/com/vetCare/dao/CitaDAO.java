package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Cita;
import com.vetCare.model.DetalleCita;

import java.sql.Connection;
import java.sql.CallableStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.time.LocalDate;
import java.util.ArrayList;
import java.sql.PreparedStatement;
import java.time.LocalTime;

public class CitaDAO {

    // REGISTRAR UNA CITA MEDIANTE EL PROCEDIMIENTO ALMACENADO
    public Cita registrar(//recibe los datos
            int idMascota,
            int idVeterinario,
            java.time.LocalDate fecha,
            java.time.LocalTime horaInicio,
            List<DetalleCita> detalles) throws SQLException {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar al menos un servicio."
            );
        }
        // CONSTRUIR EL ARREGLO JSON DE SERVICIOS
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < detalles.size(); i++) {
            DetalleCita detalle = detalles.get(i);
            if (detalle.getIdServicio() <= 0 || detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                        "El servicio o la cantidad no son válidos."
                );
            }
            if (i > 0) {
                json.append(",");
            }
            json.append("{")
                    .append("\"id_servicio\":")
                    .append(detalle.getIdServicio())
                    .append(",")
                    .append("\"cantidad\":")
                    .append(detalle.getCantidad())
                    .append("}");
        }
        json.append("]");
        // EJECUTAR EL PROCEDIMIENTO ALMACENADO
        String sql = "{CALL sp_registrar_cita(?,?,?,?,?)}";
        Cita cita = null;
        try (Connection conexion = Conexion.obtener(); CallableStatement cs = conexion.prepareCall(sql)) {
            cs.setInt(1, idMascota);
            cs.setInt(2, idVeterinario);
            cs.setDate(3, java.sql.Date.valueOf(fecha));
            cs.setTime(4, java.sql.Time.valueOf(horaInicio));
            cs.setString(5, json.toString());
            boolean hayResultados = cs.execute();//anvia los datos para registrar cita
            // RECUPERAR LOS DATOS DEVUELTOS POR MYSQL
            while (true) {
                if (hayResultados) {
                    try (ResultSet rs = cs.getResultSet()) {//recupera el codigo d cita, la hora final, el total y el estado q devuelve MySQL
                        if (rs != null && rs.next()) {
                            cita = new Cita();
                            cita.setIdCita(rs.getInt("id_cita"));
                            cita.setCodigoCita(rs.getString("codigo_cita"));
                            cita.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                            cita.setTotal(rs.getBigDecimal("total"));
                            cita.setEstado(rs.getString("estado"));
                        }
                    }
                } else if (cs.getUpdateCount() == -1) {
                    break;
                }
                hayResultados = cs.getMoreResults();
            }
        }
        if (cita == null) {
            throw new SQLException(
                    "No se recibieron los datos de la cita registrada."
            );
        }
        return cita;
    }
    // MODIFICAR UNA CITA MEDIANTE EL PROCEDIMIENTO ALMACENADO

    public Cita actualizar(
            int idCita,
            int idCliente,
            int idMascota,
            int idVeterinario,
            LocalDate fecha,
            LocalTime horaInicio,
            List<DetalleCita> detalles) throws SQLException {
        if (detalles == null || detalles.isEmpty()) {
            throw new IllegalArgumentException(
                    "Debe seleccionar al menos un servicio."
            );
        }
        // CONSTRUIR EL ARREGLO JSON DE SERVICIOS
        StringBuilder json = new StringBuilder("[");
        for (int i = 0; i < detalles.size(); i++) {
            DetalleCita detalle = detalles.get(i);
            if (detalle.getIdServicio() <= 0
                    || detalle.getCantidad() <= 0) {
                throw new IllegalArgumentException(
                        "El servicio o la cantidad no son válidos."
                );
            }
            if (i > 0) {
                json.append(",");
            }
            json.append("{")
                    .append("\"id_servicio\":")
                    .append(detalle.getIdServicio())
                    .append(",")
                    .append("\"cantidad\":")
                    .append(detalle.getCantidad())
                    .append("}");
        }
        json.append("]");
        // EJECUTAR EL PROCEDIMIENTO ALMACENADO
        String sql = "{CALL sp_modificar_cita(?,?,?,?,?,?,?)}";
        Cita cita = null;
        try (Connection conexion = Conexion.obtener(); CallableStatement cs = conexion.prepareCall(sql)) {
            cs.setInt(1, idCita);
            cs.setInt(2, idCliente);
            cs.setInt(3, idMascota);
            cs.setInt(4, idVeterinario);
            cs.setDate(5, java.sql.Date.valueOf(fecha));
            cs.setTime(6, java.sql.Time.valueOf(horaInicio));
            cs.setString(7, json.toString());
            boolean hayResultados = cs.execute();
            // RECUPERAR LOS DATOS DEVUELTOS POR MYSQL
            while (true) {
                if (hayResultados) {
                    try (ResultSet rs = cs.getResultSet()) {
                        if (rs != null && rs.next()) {
                            cita = new Cita();
                            cita.setIdCita(rs.getInt("id_cita"));
                            cita.setCodigoCita(
                                    rs.getString("codigo_cita")
                            );
                            cita.setHoraFin(
                                    rs.getTime("hora_fin").toLocalTime()
                            );
                            cita.setTotal(rs.getBigDecimal("total"));
                            cita.setEstado(rs.getString("estado"));
                        }
                    }
                } else if (cs.getUpdateCount() == -1) {
                    break;
                }
                hayResultados = cs.getMoreResults();
            }
        }
        if (cita == null) {
            throw new SQLException(
                    "No se recibieron los datos de la cita modificada."
            );
        }
        return cita;
    }

    // CONSULTAR LAS CITAS QUE OCUPAN EL HORARIO DE UN VETERINARIO
    public List<Cita> listarOcupadas(int idVeterinario, LocalDate fecha)
            throws SQLException {
        // -1 INDICA QUE NO SE DEBE EXCLUIR NINGUNA CITA
        return listarOcupadas(idVeterinario, fecha, -1);
    }
// CONSULTAR CITAS OCUPADAS EXCLUYENDO UNA CITA ESPECIFICA

    public List<Cita> listarOcupadas(int idVeterinario, LocalDate fecha,
            int idCitaExcluir) throws SQLException {
        List<Cita> citas = new ArrayList<>();
        String sql = "SELECT hora_inicio, hora_fin "
                + "FROM citas "
                + "WHERE id_veterinario = ? "
                + "AND fecha_cita = ? "
                + "AND estado IN ('Pendiente', 'Confirmada', 'En proceso') "
                + "AND id_cita <> ? "
                + "ORDER BY hora_inicio";
        try (Connection conexion = Conexion.obtener(); java.sql.PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            ps.setDate(2, java.sql.Date.valueOf(fecha));
            ps.setInt(3, idCitaExcluir);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cita cita = new Cita();
                    cita.setHoraInicio(
                            rs.getTime("hora_inicio").toLocalTime());
                    cita.setHoraFin(
                            rs.getTime("hora_fin").toLocalTime());
                    citas.add(cita);
                }
            }
        }
        return citas;
    }

    // LISTAR LAS CITAS REGISTRADAS POR UN CLIENTE
    public List<Cita> listarPorCliente(int idCliente) throws SQLException {
        List<Cita> citas = new ArrayList<>();
        String sql = "SELECT c.id_cita, c.codigo_cita, "
                + "c.id_mascota, m.nombre AS nombre_mascota, "
                + "c.id_veterinario, u.nombre_completo AS nombre_veterinario, "
                + "c.fecha_cita, c.hora_inicio, c.hora_fin, "
                + "c.total, c.estado, c.fecha_solicitud "
                + "FROM citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "INNER JOIN usuarios u ON c.id_veterinario = u.id_usuario "
                + "WHERE m.id_cliente = ? "
                + "ORDER BY c.fecha_cita DESC, c.hora_inicio DESC";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cita cita = new Cita();
                    cita.setIdCita(rs.getInt("id_cita"));
                    cita.setCodigoCita(rs.getString("codigo_cita"));
                    cita.setIdMascota(rs.getInt("id_mascota"));
                    cita.setNombreMascota(rs.getString("nombre_mascota"));
                    cita.setIdVeterinario(rs.getInt("id_veterinario"));
                    cita.setNombreVeterinario(rs.getString("nombre_veterinario"));
                    cita.setFechaCita(rs.getDate("fecha_cita").toLocalDate());
                    cita.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    cita.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    cita.setTotal(rs.getBigDecimal("total"));
                    cita.setEstado(rs.getString("estado"));
                    cita.setFechaSolicitud(rs.getTimestamp("fecha_solicitud").toLocalDateTime());
                    citas.add(cita);
                }
            }
        }
        return citas;
    }

    // LISTAR LAS CITAS ASIGNADAS A UN VETERINARIO
    public List<Cita> listarPorVeterinario(int idVeterinario)
            throws SQLException {
        List<Cita> citas = new ArrayList<>();
        String sql = "SELECT c.id_cita, c.codigo_cita, "
                + "c.id_mascota, m.nombre AS nombre_mascota, "
                + "c.id_veterinario, "
                + "u.nombre_completo AS nombre_cliente, "
                + "c.fecha_cita, c.hora_inicio, c.hora_fin, "
                + "c.total, c.estado, c.fecha_solicitud "
                + "FROM citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "INNER JOIN usuarios u ON m.id_cliente = u.id_usuario "
                + "WHERE c.id_veterinario = ? "
                + "ORDER BY c.fecha_cita ASC, c.hora_inicio ASC";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Cita cita = new Cita();
                    cita.setIdCita(rs.getInt("id_cita"));
                    cita.setCodigoCita(rs.getString("codigo_cita"));
                    cita.setIdMascota(rs.getInt("id_mascota"));
                    cita.setNombreMascota(rs.getString("nombre_mascota"));
                    cita.setNombreCliente(rs.getString("nombre_cliente"));
                    cita.setIdVeterinario(rs.getInt("id_veterinario"));
                    cita.setFechaCita(rs.getDate("fecha_cita").toLocalDate());
                    cita.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    cita.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    cita.setTotal(rs.getBigDecimal("total"));
                    cita.setEstado(rs.getString("estado"));
                    cita.setFechaSolicitud(rs.getTimestamp("fecha_solicitud").toLocalDateTime());
                    citas.add(cita);
                }
            }
        }
        return citas;
    }

    // CONFIRMAR UNA CITA ASIGNADA AL VETERINARIO
    public boolean confirmar(int idCita, int idVeterinario)
            throws SQLException {
        String sql = "UPDATE citas "
                + "SET estado = 'Confirmada' "
                + "WHERE id_cita = ? "
                + "AND id_veterinario = ? "
                + "AND estado = 'Pendiente'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idVeterinario);
            return ps.executeUpdate() > 0;
        }
    }

    // RECHAZAR UNA CITA ASIGNADA AL VETERINARIO
    public boolean rechazar(int idCita, int idVeterinario)
            throws SQLException {
        String sql = "UPDATE citas "
                + "SET estado = 'Rechazada' "
                + "WHERE id_cita = ? "
                + "AND id_veterinario = ? "
                + "AND estado = 'Pendiente'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idVeterinario);
            return ps.executeUpdate() > 0;
        }
    }
    // OBTENER EL ID DEL CLIENTE PROPIETARIO DE UNA CITA
    public int obtenerIdClientePorCita(int idCita, int idVeterinario)
            throws SQLException {
        String sql = "SELECT m.id_cliente "
                + "FROM citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "WHERE c.id_cita = ? "
                + "AND c.id_veterinario = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idVeterinario);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("id_cliente");
                }
            }
        }
        return 0;
    }

    // INICIAR LA ATENCION DE UNA CITA ASIGNADA AL VETERINARIO
    public boolean iniciarAtencion(int idCita, int idVeterinario)
            throws SQLException {
        String sql = "UPDATE citas "
                + "SET estado = 'En proceso' "
                + "WHERE id_cita = ? "
                + "AND id_veterinario = ? "
                + "AND estado = 'Confirmada'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idVeterinario);
            return ps.executeUpdate() > 0;
        }
    }

    // CANCELAR UNA CITA DEL CLIENTE
    public boolean cancelar(int idCita, int idCliente) throws SQLException {
        String sql = "UPDATE citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "SET c.estado = 'Cancelada' "
                + "WHERE c.id_cita = ? "
                + "AND m.id_cliente = ? "
                + "AND c.estado = 'Pendiente'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idCliente);
            return ps.executeUpdate() > 0;
        }
    }

    // BUSCAR UNA CITA PENDIENTE QUE PERTENEZCA AL CLIENTE
    public Cita buscarPendientePorCliente(int idCita, int idCliente)
            throws SQLException {
        String sql = "SELECT c.* "
                + "FROM citas c "
                + "INNER JOIN mascotas m ON c.id_mascota = m.id_mascota "
                + "WHERE c.id_cita = ? "
                + "AND m.id_cliente = ? "
                + "AND c.estado = 'Pendiente'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCita);
            ps.setInt(2, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Cita cita = new Cita();
                    cita.setIdCita(rs.getInt("id_cita"));
                    cita.setCodigoCita(rs.getString("codigo_cita"));
                    cita.setIdMascota(rs.getInt("id_mascota"));
                    cita.setIdVeterinario(rs.getInt("id_veterinario"));
                    cita.setFechaCita(rs.getDate("fecha_cita").toLocalDate());
                    cita.setHoraInicio(rs.getTime("hora_inicio").toLocalTime());
                    cita.setHoraFin(rs.getTime("hora_fin").toLocalTime());
                    cita.setTotal(rs.getBigDecimal("total"));
                    cita.setEstado(rs.getString("estado"));
                    return cita;
                }
            }
        }
        return null;
    }
}
