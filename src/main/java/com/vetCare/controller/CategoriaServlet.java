package com.vetCare.controller;

import com.vetCare.dao.CategoriaDAO;
import com.vetCare.model.Categoria;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "CategoriaServlet", urlPatterns = {"/categorias"})
public class CategoriaServlet extends HttpServlet {

    private CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String accion = request.getParameter("accion");
        try {
            if ("nuevo".equals(accion)) {
                request.getRequestDispatcher("/WEB-INF/jsp/categorias/form.jsp")
                        .forward(request, response);
                return;
            }
            // Si la accion es editar, buscar la categoria seleccionada
            if ("editar".equals(accion)) {
                String id = request.getParameter("id");
                if (id == null || !id.matches("\\d+")) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "Identificador de categoria invalido.");
                    return;
                }
                int idCategoria = Integer.parseInt(id);
                Categoria categoria = categoriaDAO.buscarPorId(idCategoria);
                if (categoria == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontro la categoria.");
                    return;
                }
                request.setAttribute("categoria", categoria);
                request.getRequestDispatcher("/WEB-INF/jsp/categorias/form.jsp")
                        .forward(request, response);
            } else {
                // Mostrar el listado de categorias
                List<Categoria> categorias = categoriaDAO.listar();
                request.setAttribute("categorias", categorias);
                request.getRequestDispatcher("/WEB-INF/jsp/categorias/listar.jsp")
                        .forward(request, response);
            }
        } catch (SQLException e) {
            throw new ServletException("Error al consultar las categorías", e);
        }
    }
//este metodo recibe los datos que el administrador escriba en el form.jsp y utilizara CategoriaDAO para guardarlos

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // Obtener los datos del formulario
        String id = request.getParameter("idCategoria");
        String nombre = request.getParameter("nombre");
        String descripcion = request.getParameter("descripcion");
        // Identificar si se desea activar o desactivar una categoría
        String accion = request.getParameter("accion");
        if ("activar".equals(accion) || "desactivar".equals(accion)) {
            // Validar el identificador
            if (id == null || !id.matches("\\d+")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Identificador de categoria inválido.");
                return;
            }
            int idCategoria = Integer.parseInt(id);
            try {
                // Comprobar que la categoria exista
                Categoria existente = categoriaDAO.buscarPorId(idCategoria);
                if (existente == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontro la categoria.");
                    return;
                }
                // Ejecutar la accion solicitada
                if ("activar".equals(accion)) {
                    categoriaDAO.activar(idCategoria);
                } else {
                    categoriaDAO.desactivar(idCategoria);
                }
                // Regresar al listado de categorias
                response.sendRedirect(request.getContextPath() + "/categorias");
            } catch (SQLException e) {
                throw new ServletException("Error al cambiar el estado de la categoría", e);
            }
            return;
        }
        // Validar que el nombre no este vacio
        if (nombre == null || nombre.trim().isEmpty()) {
            request.setAttribute("error", "El nombre de la categoria es obligatorio.");
            request.getRequestDispatcher("/WEB-INF/jsp/categorias/form.jsp")
                    .forward(request, response);
            return;
        }
        // Crear el objeto categoria
        Categoria categoria = new Categoria();
        categoria.setNombre(nombre.trim());
        categoria.setDescripcion(
                descripcion == null ? "" : descripcion.trim()
        );
        try {
            // Determinar si se esta registrando o editando
            if (id == null || id.trim().isEmpty()) {
                // Verificar si el nombre ya existe
                if (categoriaDAO.existeNombre(categoria.getNombre())) {
                    request.setAttribute("error",
                            "Ya existe una categoria con ese nombre.");
                    request.getRequestDispatcher("/WEB-INF/jsp/categorias/form.jsp")
                            .forward(request, response);
                    return;
                }
                // Registrar una nueva categoria
                categoriaDAO.registrar(categoria);
            } else {
                // Validar el identificador
                if (!id.matches("\\d+")) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "Identificador de categoría inválido.");
                    return;
                }
                int idCategoria = Integer.parseInt(id);
                // Comprobar que la categoria exista
                Categoria existente = categoriaDAO.buscarPorId(idCategoria);
                if (existente == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontro la categoria.");
                    return;
                }
                // Verificar si el nombre pertenece a otra categoria
                if (categoriaDAO.existeNombreExceptoId(
                        categoria.getNombre(), idCategoria)) {
                    categoria.setIdCategoria(idCategoria);
                    request.setAttribute("categoria", categoria);
                    request.setAttribute("error",
                            "Otra categoria ya utiliza ese nombre.");
                    request.getRequestDispatcher("/WEB-INF/jsp/categorias/form.jsp")
                            .forward(request, response);
                    return;
                }
                // Asignar el identificador y actualizar
                categoria.setIdCategoria(idCategoria);
                categoriaDAO.actualizar(categoria);
            }
            // Regresar al listado
            response.sendRedirect(request.getContextPath() + "/categorias");
        } catch (SQLException e) {
            throw new ServletException("Error al guardar la categoría", e);
        }
    }

}
