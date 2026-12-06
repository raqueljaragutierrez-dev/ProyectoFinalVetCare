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

    public List<Servicio> listarActivos() throws SQLException {
        List<Servicio> servicios = new ArrayList<>();//crea una lista vacia donde guardamos los servicios y devuelve una lista de objetos de tipo Servicio
        String sql = "SELECT * FROM servicios "//consulta los registros de la tabla servicios
                   + "WHERE estado = 'Activo' "// evita mostrar servicios desactivados
                   + "ORDER BY nombre";
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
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
}
