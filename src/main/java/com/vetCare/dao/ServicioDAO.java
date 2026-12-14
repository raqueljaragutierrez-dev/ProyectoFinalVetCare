package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Servicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServicioDAO {

    //SOLAMENTE DEVUELVE SERVICIOS ACTIVOS
    public List<Servicio> listarActivos() throws SQLException {
        List<Servicio> servicios = new ArrayList<>();//crea una lista vacia donde guardamos los servicios y devuelve una lista de objetos de tipo Servicio
        String sql = "SELECT * FROM servicios "//consulta los registros de la tabla servicios
                + "WHERE estado = 'Activo' "// evita mostrar servicios desactivados
                + "ORDER BY nombre";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {//recorre cada registro q devuelve MySQL
                Servicio servicio = new Servicio();//crea un objeto para guardar los datos d cada servicio

                servicio.setIdServicio(rs.getInt("id_servicio"));
                servicio.setIdCategoria(rs.getInt("id_categoria"));
                servicio.setNombre(rs.getString("nombre"));
                servicio.setDescripcion(rs.getString("descripcion"));
                servicio.setPrecio(rs.getBigDecimal("precio"));
                servicio.setDuracionMinutos(rs.getInt("duracion_minutos"));
                servicio.setImagen(rs.getString("imagen"));
                servicio.setEstado(rs.getString("estado"));
                servicios.add(servicio);//agrega cada objeto a la lista
            }
        }

        return servicios;//devuelve la lista completa
    }

    // CONSULTAR TODOS LOS SERVICIOS PARA ADMINISTRACION, ACTIVOS E INACTIVOS
    public List<Servicio> listarTodos() throws SQLException {
        List<Servicio> servicios = new ArrayList<>();
        String sql = "SELECT * FROM servicios ORDER BY nombre";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Servicio servicio = new Servicio();
                servicio.setIdServicio(rs.getInt("id_servicio"));
                servicio.setIdCategoria(rs.getInt("id_categoria"));
                servicio.setNombre(rs.getString("nombre"));
                servicio.setDescripcion(rs.getString("descripcion"));
                servicio.setPrecio(rs.getBigDecimal("precio"));
                servicio.setDuracionMinutos(rs.getInt("duracion_minutos"));
                servicio.setImagen(rs.getString("imagen"));
                servicio.setEstado(rs.getString("estado"));
                servicios.add(servicio);
            }
        }
        return servicios;
    }

    // BUSCAR UN SERVICIO POR SU IDENTIFICADOR
    public Servicio buscarPorId(int idServicio) throws SQLException {
        String sql = "SELECT * FROM servicios WHERE id_servicio = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Servicio servicio = new Servicio();
                    servicio.setIdServicio(rs.getInt("id_servicio"));
                    servicio.setIdCategoria(rs.getInt("id_categoria"));
                    servicio.setNombre(rs.getString("nombre"));
                    servicio.setDescripcion(rs.getString("descripcion"));
                    servicio.setPrecio(rs.getBigDecimal("precio"));
                    servicio.setDuracionMinutos(rs.getInt("duracion_minutos"));
                    servicio.setImagen(rs.getString("imagen"));
                    servicio.setEstado(rs.getString("estado"));
                    return servicio;
                }
            }
        }
        return null;
    }
    // REGISTRAR UN NUEVO SERVICIO
    public boolean registrar(Servicio servicio) throws SQLException {
        String sql = "INSERT INTO servicios "
                + "(id_categoria, nombre, descripcion, precio, "
                + "duracion_minutos, imagen, estado) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, servicio.getIdCategoria());
            ps.setString(2, servicio.getNombre());
            ps.setString(3, servicio.getDescripcion());
            ps.setBigDecimal(4, servicio.getPrecio());
            ps.setInt(5, servicio.getDuracionMinutos());
            ps.setString(6, servicio.getImagen());
            ps.setString(7, "Activo");
            return ps.executeUpdate() > 0;
        }
    }
    // ACTUALIZAR LOS DATOS DE UN SERVICIO
     public boolean actualizar(Servicio servicio) throws SQLException {
        String sql = "UPDATE servicios "
                + "SET id_categoria = ?, nombre = ?, descripcion = ?, "
                + "precio = ?, duracion_minutos = ?, imagen = ? "
                + "WHERE id_servicio = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, servicio.getIdCategoria());
            ps.setString(2, servicio.getNombre());
            ps.setString(3, servicio.getDescripcion());
            ps.setBigDecimal(4, servicio.getPrecio());
            ps.setInt(5, servicio.getDuracionMinutos());
            ps.setString(6, servicio.getImagen());
            ps.setInt(7, servicio.getIdServicio());
            return ps.executeUpdate() > 0;
        }
    }
    // DESACTIVAR UN SERVICIO
    public boolean desactivar(int idServicio) throws SQLException {
        String sql = "UPDATE servicios "
                + "SET estado = 'Inactivo' "
                + "WHERE id_servicio = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            return ps.executeUpdate() > 0;
        }
    }
    // ACTIVAR UN SERVICIO
    public boolean activar(int idServicio) throws SQLException {
        String sql = "UPDATE servicios "
                + "SET estado = 'Activo' "
                + "WHERE id_servicio = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idServicio);
            return ps.executeUpdate() > 0;
        }
    }
}
