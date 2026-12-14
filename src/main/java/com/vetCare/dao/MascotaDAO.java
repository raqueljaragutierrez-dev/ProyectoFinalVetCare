package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Mascota;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MascotaDAO {

    // REGISTRAR UNA MASCOTA
    public boolean registrar(Mascota mascota) throws SQLException {
        String sql = "INSERT INTO mascotas "
                + "(id_cliente, nombre, especie, raza, fecha_nacimiento, "
                + "sexo, peso, observaciones, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, 'Activo')";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, mascota.getIdCliente());
            ps.setString(2, mascota.getNombre());
            ps.setString(3, mascota.getEspecie());
            ps.setString(4, mascota.getRaza());
            ps.setDate(5, mascota.getFechaNacimiento() == null
                    ? null : java.sql.Date.valueOf(mascota.getFechaNacimiento()));
            ps.setString(6, mascota.getSexo());
            ps.setBigDecimal(7, mascota.getPeso());
            ps.setString(8, mascota.getObservaciones());
            return ps.executeUpdate() > 0;
        }
    }

    // LISTAR LAS MASCOTAS DE UN CLIENTE
    public List<Mascota> listarPorCliente(int idCliente) throws SQLException {
        List<Mascota> mascotas = new ArrayList<>();
        String sql = "SELECT * FROM mascotas WHERE id_cliente = ? AND estado = 'Activo' ORDER BY nombre";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mascota mascota = new Mascota();
                    mascota.setIdMascota(rs.getInt("id_mascota"));
                    mascota.setIdCliente(rs.getInt("id_cliente"));
                    mascota.setNombre(rs.getString("nombre"));
                    mascota.setEspecie(rs.getString("especie"));
                    mascota.setRaza(rs.getString("raza"));
                    java.sql.Date fecha = rs.getDate("fecha_nacimiento");
                    mascota.setFechaNacimiento(fecha == null ? null : fecha.toLocalDate());
                    mascota.setSexo(rs.getString("sexo"));
                    mascota.setPeso(rs.getBigDecimal("peso"));
                    mascota.setObservaciones(rs.getString("observaciones"));
                    mascota.setEstado(rs.getString("estado"));
                    mascotas.add(mascota);
                }
            }
        }
        return mascotas;
    }

    // BUSCAR UNA MASCOTA PERTENECIENTE A UN CLIENTE
    public Mascota buscarPorId(int idMascota, int idCliente) throws SQLException {
        String sql = "SELECT * FROM mascotas "
                + "WHERE id_mascota = ? AND id_cliente = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idMascota);
            ps.setInt(2, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Mascota mascota = new Mascota();
                    mascota.setIdMascota(rs.getInt("id_mascota"));
                    mascota.setIdCliente(rs.getInt("id_cliente"));
                    mascota.setNombre(rs.getString("nombre"));
                    mascota.setEspecie(rs.getString("especie"));
                    mascota.setRaza(rs.getString("raza"));
                    java.sql.Date fecha = rs.getDate("fecha_nacimiento");
                    mascota.setFechaNacimiento(fecha == null ? null : fecha.toLocalDate());
                    mascota.setSexo(rs.getString("sexo"));
                    mascota.setPeso(rs.getBigDecimal("peso"));
                    mascota.setObservaciones(rs.getString("observaciones"));
                    mascota.setEstado(rs.getString("estado"));
                    return mascota;
                }
            }
        }
        return null;
    }

    // ACTUALIZAR LOS DATOS DE UNA MASCOTA
    public boolean actualizar(Mascota mascota) throws SQLException {
        String sql = "UPDATE mascotas SET nombre = ?, especie = ?, "
                + "raza = ?, fecha_nacimiento = ?, sexo = ?, "
                + "peso = ?, observaciones = ? "
                + "WHERE id_mascota = ? AND id_cliente = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, mascota.getNombre());
            ps.setString(2, mascota.getEspecie());
            ps.setString(3, mascota.getRaza());
            ps.setDate(4, mascota.getFechaNacimiento() == null
                    ? null : java.sql.Date.valueOf(mascota.getFechaNacimiento()));
            ps.setString(5, mascota.getSexo());
            ps.setBigDecimal(6, mascota.getPeso());
            ps.setString(7, mascota.getObservaciones());
            ps.setInt(8, mascota.getIdMascota());
            ps.setInt(9, mascota.getIdCliente());
            return ps.executeUpdate() > 0;
        }
    }

    // DESACTIVAR UNA MASCOTA
    public boolean desactivar(int idMascota, int idCliente) throws SQLException {
        String sql = "UPDATE mascotas SET estado = 'Inactivo' "
                + "WHERE id_mascota = ? AND id_cliente = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idMascota);
            ps.setInt(2, idCliente);
            return ps.executeUpdate() > 0;
        }
    }

    // LISTAR MASCOTAS INACTIVAS DE UN CLIENTE
    public List<Mascota> listarInactivasPorCliente(int idCliente) throws SQLException {
        List<Mascota> mascotas = new ArrayList<>();
        String sql = "SELECT * FROM mascotas "
                + "WHERE id_cliente = ? AND estado = 'Inactivo' "
                + "ORDER BY nombre";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCliente);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mascota mascota = new Mascota();
                    mascota.setIdMascota(rs.getInt("id_mascota"));
                    mascota.setIdCliente(rs.getInt("id_cliente"));
                    mascota.setNombre(rs.getString("nombre"));
                    mascota.setEspecie(rs.getString("especie"));
                    mascota.setRaza(rs.getString("raza"));
                    java.sql.Date fecha = rs.getDate("fecha_nacimiento");
                    if (fecha != null) {
                        mascota.setFechaNacimiento(fecha.toLocalDate());
                    }
                    mascota.setSexo(rs.getString("sexo"));
                    mascota.setPeso(rs.getBigDecimal("peso"));
                    mascota.setObservaciones(rs.getString("observaciones"));
                    mascota.setEstado(rs.getString("estado"));
                    mascotas.add(mascota);
                }
            }
        }
        return mascotas;
    }
    // ACTIVAR MASCOTA DE UN CLIENTE
    public boolean activar(int idMascota, int idCliente) throws SQLException {
        String sql = "UPDATE mascotas SET estado = 'Activo' "
                + "WHERE id_mascota = ? AND id_cliente = ? "
                + "AND estado = 'Inactivo'";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idMascota);
            ps.setInt(2, idCliente);
            return ps.executeUpdate() > 0;
        }
    }
}
