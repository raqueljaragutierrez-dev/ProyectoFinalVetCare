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
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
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
    public boolean registrar(Categoria categoria) throws SQLException {//recibe un objeto d tipo Categoria
        String sql = "INSERT INTO categorias (nombre, descripcion, estado)"//prepara la consulta
                + "VALUES (?, ?, ?)";//? SON ESPACIOS q llenaremos con los valores del objeto
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());//asigna los valores
            ps.setString(2, categoria.getDescripcion());
            ps.setString(3, "Activo");
            return ps.executeUpdate() > 0;//ejecuta el insert y devuelve true si se inserto al menos un elemento, false si no se inserto ningun registro
        }
    }

    //metodo que permite cambiar el nombre o la descripcion de una categoria q ya existe
    public boolean actualizar(Categoria categoria) throws SQLException {
        String sql = "UPDATE categorias "//indica que vamos a modificar un registro de la tabla
                + "SET nombre = ?, descripcion = ? "//establece los nuevos valores a modificar
                + "WHERE id_categoria = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, categoria.getNombre());//asigna el nuevo nombre y la descripcion
            ps.setString(2, categoria.getDescripcion());
            ps.setInt(3, categoria.getIdCategoria());//indica el id de la categoria q queremos actualizar
            return ps.executeUpdate() > 0;//comprueba si se modifico algun registro
        }
    }
    //desactivar categorias

    public boolean desactivar(int idCategoria) throws SQLException {
        String sql = "UPDATE categorias "
                + "SET estado = 'Inactivo' "
                + "WHERE id_categoria = ?";//identifica la categoria q queremos desctivar
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);//asigna el identificador recibido
            return ps.executeUpdate() > 0;
        }
    }

    //activar categorias
    public void activar(int idCategoria) throws SQLException {
        String sql = "UPDATE categorias SET estado = 'Activo' "
                + "WHERE id_categoria = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            ps.executeUpdate();
        }
    }

    //consulta la tabla de categoria para buscar si ese nombre ya esta refistrado
    public boolean existeNombre(String nombre) throws SQLException {
        String sql = "SELECT COUNT(*) FROM categorias WHERE LOWER(nombre) = LOWER(?)";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombre);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }

    //busca una categoria por su id
    public Categoria buscarPorId(int idCategoria) throws SQLException {
        String sql = "SELECT * FROM categorias WHERE id_categoria = ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setInt(1, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Categoria categoria = new Categoria();
                    categoria.setIdCategoria(rs.getInt("id_categoria"));
                    categoria.setNombre(rs.getString("nombre"));
                    categoria.setDescripcion(rs.getString("descripcion"));
                    categoria.setEstado(rs.getString("estado"));
                    return categoria;
                }
            }
        }
        return null;
    }

    //cuando se edita una categoria debe conservar su nombre,si el administrador intenta cambiarla a Vacunacion,
    //pero ya existe otra categoria con ese nombre: debe impedirse.
    public boolean existeNombreExceptoId(String nombre, int idCategoria)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM categorias "
                + "WHERE LOWER(nombre) = LOWER(?) "
                + "AND id_categoria != ?";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql)) {
            ps.setString(1, nombre);
            ps.setInt(2, idCategoria);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }
        }
        return false;
    }
    // CONSULTAR SOLAMENTE LAS CATEGORIAS ACTIVAS
    public List<Categoria> listarActivas() throws SQLException {
        List<Categoria> categorias = new ArrayList<>();
        String sql = "SELECT * FROM categorias "
                + "WHERE estado = 'Activo' "
                + "ORDER BY nombre";
        try (Connection conexion = Conexion.obtener(); PreparedStatement ps = conexion.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Categoria categoria = new Categoria();
                categoria.setIdCategoria(rs.getInt("id_categoria"));
                categoria.setNombre(rs.getString("nombre"));
                categoria.setDescripcion(rs.getString("descripcion"));
                categoria.setEstado(rs.getString("estado"));
                categorias.add(categoria);
            }
        }
        return categorias;
    }
}
