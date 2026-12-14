
package com.vetCare.controller;

import com.vetCare.dao.HistorialAccionDAO;
import com.vetCare.model.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebServlet(name = "HistorialServlet", urlPatterns = {"/admin/historial"})
public class HistorialServlet extends HttpServlet {

    private final HistorialAccionDAO historialDAO = new HistorialAccionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        // Verificar que exista una sesión
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        // Verificar que el usuario sea administrador
        if (usuario.getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        try {
            request.setAttribute("historial", historialDAO.listarTodos());

            request.getRequestDispatcher(
                    "/WEB-INF/jsp/admin/historial.jsp"
            ).forward(request, response);

        } catch (SQLException e) {
            throw new ServletException(
                    "Ocurrió un problema al consultar el historial de acciones.", e
            );
        }
    }
}