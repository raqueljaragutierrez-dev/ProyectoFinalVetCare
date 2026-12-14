package com.vetCare.controller;

import com.vetCare.dao.DisponibilidadDAO;
import com.vetCare.model.Disponibilidad;
import com.vetCare.model.Usuario;
import com.vetCare.dao.UsuarioDAO;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "DisponibilidadServlet", urlPatterns = {"/admin/disponibilidad"})
public class DisponibilidadServlet extends HttpServlet {

    private final DisponibilidadDAO disponibilidadDAO = new DisponibilidadDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        if (usuario.getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String accion = request.getParameter("accion");
        try {
            if ("nuevo".equals(accion)) {
                request.setAttribute("veterinarios", usuarioDAO.listarVeterinarios());
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/admin/disponibilidad/form.jsp")
                        .forward(request, response);
            } else if ("editar".equals(accion)) {
                int idDisponibilidad = Integer.parseInt(
                        request.getParameter("id"));
                Disponibilidad disponibilidad
                        = disponibilidadDAO.buscarPorId(idDisponibilidad);
                if (disponibilidad == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND);
                    return;
                }
                request.setAttribute("disponibilidad", disponibilidad);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/admin/disponibilidad/editar.jsp")
                        .forward(request, response);
            } else {
                List<Disponibilidad> horarios
                        = disponibilidadDAO.listarTodos();
                request.setAttribute("horarios", horarios);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/admin/disponibilidad/administrar.jsp")
                        .forward(request, response);
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException(
                    "Ocurrio un problema al consultar la disponibilidad.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        if (usuario.getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }
        String accion = request.getParameter("accion");
        String mensaje;
        try {
            if ("registrar".equals(accion)) {
                Disponibilidad disponibilidad = obtenerDatos(request);
                if (disponibilidad.getHoraFin()
                        .compareTo(disponibilidad.getHoraInicio()) <= 0) {
                    mensaje = "La hora de finalizacion debe ser posterior a la hora de inicio.";
                } else if (!disponibilidadDAO.esVeterinarioActivo(
                        disponibilidad.getIdVeterinario())) {
                    mensaje = "Debe seleccionar un veterinario activo.";
                } else if (disponibilidadDAO.existeHorario(
                        disponibilidad.getIdVeterinario(),
                        disponibilidad.getDiaSemana())) {
                    mensaje = "Ese veterinario ya tiene un horario registrado para ese día.";
                } else {
                    boolean registrado = disponibilidadDAO.registrar(disponibilidad);
                    mensaje = registrado
                            ? "El horario se registro correctamente."
                            : "No fue posible registrar el horario.";
                }
            } else if ("actualizar".equals(accion)) {
                Disponibilidad disponibilidad = obtenerDatos(request);
                disponibilidad.setIdDisponibilidad(
                        Integer.parseInt(request.getParameter("idDisponibilidad")));
                if (disponibilidad.getHoraFin()
                        .compareTo(disponibilidad.getHoraInicio()) <= 0) {
                    mensaje = "La hora de finalizacion debe ser posterior a la hora de inicio.";
                } else if (!disponibilidadDAO.esVeterinarioActivo(
                        disponibilidad.getIdVeterinario())) {
                    mensaje = "El veterinario debe estar activo para modificar su horario.";
                } else if (disponibilidadDAO.existeHorarioOtro(
                        disponibilidad.getIdVeterinario(),
                        disponibilidad.getDiaSemana(),
                        disponibilidad.getIdDisponibilidad())) {
                    mensaje = "Ese veterinario ya tiene otro horario registrado para ese día.";
                } else {
                    boolean actualizado = disponibilidadDAO.actualizar(disponibilidad);
                    mensaje = actualizado
                            ? "El horario se modifico correctamente."
                            : "No fue posible modificar el horario.";
                }
            } else if ("cambiarEstado".equals(accion)) {
                int idDisponibilidad = Integer.parseInt(
                        request.getParameter("idDisponibilidad"));
                String estado = request.getParameter("estado");
                if (!"Activo".equals(estado) && !"Inactivo".equals(estado)) {
                    mensaje = "El estado indicado no es válido.";
                } else {
                    boolean actualizado = disponibilidadDAO.cambiarEstado(
                            idDisponibilidad, estado);
                    mensaje = actualizado
                            ? "El estado del horario se actualizo correctamente."
                            : "No fue posible actualizar el estado.";
                }
            } else {
                mensaje = "La accion solicitada no es válida.";
            }
        } catch (SQLException | NumberFormatException e) {
            throw new ServletException(
                    "Ocurrio un problema al procesar la disponibilidad.", e);
        }
        sesion.setAttribute("mensajeDisponibilidad", mensaje);

        response.sendRedirect(
                request.getContextPath() + "/admin/disponibilidad");
    }
    private Disponibilidad obtenerDatos(HttpServletRequest request) {
        Disponibilidad disponibilidad = new Disponibilidad();
        disponibilidad.setIdVeterinario(
                Integer.parseInt(request.getParameter("idVeterinario")));
        disponibilidad.setDiaSemana(
                request.getParameter("diaSemana"));
        disponibilidad.setHoraInicio(
                java.time.LocalTime.parse(request.getParameter("horaInicio")));
        disponibilidad.setHoraFin(
                java.time.LocalTime.parse(request.getParameter("horaFin")));
        return disponibilidad;
    }
}
