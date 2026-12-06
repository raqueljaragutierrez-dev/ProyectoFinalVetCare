
package com.vetCare.dao;

import com.vetCare.config.Conexion;
import com.vetCare.model.Categoria;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class CategoriaDAO {

    public List<Categoria> listar() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();//devuelve una lista de categorias
        String sql = "SELECT * FROM categorias ORDER BY nombre";
        try (Connection conexion = Conexion.obtener();
             PreparedStatement ps = conexion.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categoria categoria = new Categoria();
                categoria.setIdCategoria(
                        rs.getInt("id_categoria"));
                categoria.setNombre(
                        rs.getString("nombre"));
                categoria.setDescripcion(
                        rs.getString("descripcion"));
                categoria.setEstado(
                        rs.getString("estado"));
                categorias.add(categoria);
            }
        }

        return categorias;//devuelve todas las categorias consultadas
    }
    //GUARDAR UNA NUEVA CATEGORIA EN LA BASE D DATOS
    public boolean registrar(Categoria categoria)throws SQLException{//recibe un objeto d tipo Categoria
        String sql= "INSERT INTO categorias (nombre, descripcion, estado)"//prepara la consulta
                + "VALUES (?, ?, ?)";//? SON ESPACIOS q llenaremos con los valores del objeto
        try(Connection conexion = Conexion.obtener();
              PreparedStatement ps= conexion.prepareStatement(sql)){
            ps.setString(1, categoria.getNombre());//asigna los valores
            ps.setString(2, categoria.getDescripcion());
            ps.setString(3, "Activo");
            return ps.executeUpdate()>0;//ejecuta el insert y devuelve true si se inserto al menos un elemento, false si no se inserto ningun registro
        }
    }
    //metodo que permite cambiar el nombre o la descripcion de una categoria q ya existe
     public boolean actualizar(Categoria categoria)throws SQLException{
        String sql= "UPDATE categorias "//indica que vamos a modificar un registro de la tabla
                + "SET nombre = ?, descripcion = ? "//establece los nuevos valores a modificar
                + "WHERE id_categoria = ?";
        try(Connection conexion = Conexion.obtener();
              PreparedStatement ps= conexion.prepareStatement(sql)){
            ps.setString(1, categoria.getNombre());//asigna el nuevo nombre y la descripcion
            ps.setString(2, categoria.getDescripcion());
            ps.setInt(3, categoria.getIdCategoria());//indica el id de la categoria q queremos actualizar
            return ps.executeUpdate()>0;//comprueba si se modifico algun registro
        }
    }
     //desactivar categorias
      public boolean desactivar(int idCategoria)throws SQLException{
        String sql= "UPDATE categorias "
                + "SET estado = 'Inactivo' "
                + "WHERE id_categoria = ?";//identifica la categoria q queremos desctivar
        try(Connection conexion = Conexion.obtener();
              PreparedStatement ps= conexion.prepareStatement(sql)){
            ps.setInt(1, idCategoria);//asigna el identificador recibido
            return ps.executeUpdate()>0;
        }
    }
}
