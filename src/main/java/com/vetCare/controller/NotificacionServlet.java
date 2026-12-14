package com.vetCare.controller;

import com.vetCare.dao.NotificacionDAO;
import com.vetCare.model.Notificacion;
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

@WebServlet(name = "NotificacionServlet", urlPatterns = {"/notificaciones"})
public class NotificacionServlet extends HttpServlet {

    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

    // CONSULTAR NOTIFICACIONES
    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        try {
            List<Notificacion> notificaciones
                    = notificacionDAO.listarPorUsuario(usuario.getIdUsuario());
            int cantidadNoLeidas
                    = notificacionDAO.contarNoLeidas(usuario.getIdUsuario());
            request.setAttribute("notificaciones", notificaciones);
            request.setAttribute("cantidadNoLeidas", cantidadNoLeidas);
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/notificaciones/administrar.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            throw new ServletException(
                    "Ocurrio un problema al consultar las notificaciones.", e);
        }
    }

    // MARCAR NOTIFICACIONES COMO LEIDAS
    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        String accion = request.getParameter("accion");
        try {
            if ("marcar".equals(accion)) {
                int idNotificacion = Integer.parseInt(
                        request.getParameter("idNotificacion"));
                notificacionDAO.marcarComoLeida(
                        idNotificacion, usuario.getIdUsuario());
            } else if ("marcarTodas".equals(accion)) {
                notificacionDAO.marcarTodasComoLeidas(
                        usuario.getIdUsuario());
            }
            response.sendRedirect(
                    request.getContextPath() + "/notificaciones");
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException(
                    "Ocurrio un problema al actualizar las notificaciones.", e);
        }
    }
}
