package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.ReporteServicio;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ReporteDAO {

    public List<ReporteServicio> listarServiciosMasSolicitados()
            throws SQLException {
        List<ReporteServicio> lista = new ArrayList<>();
        String sql = "SELECT id_servicio, servicio, "
                + "cantidad_solicitada, cantidad_citas "
                + "FROM vw_servicios_mas_solicitados";
        try (Connection conexion = Conexion.obtener(); 
                PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ReporteServicio reporte = new ReporteServicio();
                reporte.setIdServicio(rs.getInt("id_servicio"));
                reporte.setServicio(rs.getString("servicio"));
                reporte.setCantidadSolicitada(rs.getInt("cantidad_solicitada"));
                reporte.setCantidadCitas(rs.getInt("cantidad_citas"));
                lista.add(reporte);
            }
        }
        return lista;
    }
}
