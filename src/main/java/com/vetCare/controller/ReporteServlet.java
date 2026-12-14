package com.vetCare.controller;

import com.vetCare.dao.ReporteDAO;
import com.vetCare.model.ReporteServicio;
import com.vetCare.model.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "ReporteServlet", urlPatterns = {"/admin/reportes"})
public class ReporteServlet extends HttpServlet {

    private final ReporteDAO reporteDAO = new ReporteDAO();

    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        // Verificar que exista una sesion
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
            request.setAttribute("servicios",
                    reporteDAO.listarServiciosMasSolicitados());
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/admin/reportes.jsp"
            ).forward(request, response);
        } catch (SQLException e) {throw new ServletException(
                    "Ocurrió un problema al consultar el reporte de servicios.",e
            );
        }
    }
}
