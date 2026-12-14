package com.vetCare.controller;

import com.vetCare.dao.NotaVeterinarioDAO;
import com.vetCare.model.NotaVeterinaria;
import com.vetCare.model.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "NotaVeterinarioServlet",
        urlPatterns = {"/registrar-nota-veterinaria"})
public class NotaVeterinarioServlet extends HttpServlet {

    private NotaVeterinarioDAO notaDAO = new NotaVeterinarioDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession sesion = request.getSession(false);
        // VERIFICAR SI EL USUARIO INICIO SESION
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        // VERIFICAR QUE SEA UN VETERINARIO
        if (usuario.getIdRol() != 2) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para realizar esta acción.");
            return;
        }
        try {
            int idCita = Integer.parseInt(request.getParameter("idCita"));
            // CONSULTAR UNA NOTA EXISTENTE
            if ("ver".equals(request.getParameter("accion"))) {
                NotaVeterinaria nota = notaDAO.buscarPorCitaYVeterinario(
                        idCita, usuario.getIdUsuario());
                if (nota == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontro la nota veterinaria.");
                    return;
                }
                request.setAttribute("nota", nota);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/veterinario/consulta.jsp"
                ).forward(request, response);
            } else {
                // ABRIR FORMULARIO PARA REGISTRAR UNA NOTA
                request.setAttribute("idCita", idCita);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/veterinario/nota.jsp"
                ).forward(request, response);
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "El identificador de la cita no es válido.");
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrió un problema al consultar la nota.");
        }
    }
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        // VERIFICAR SI EL USUARIO INICIO SESION
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        // VERIFICAR QUE SEA UN VETERINARIO
        if (usuario.getIdRol() != 2) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para realizar esta acción.");
            return;
        }
        try {
            int idCita = Integer.parseInt(
                    request.getParameter("idCita"));
            String motivo = request.getParameter("motivoConsulta");
            String diagnostico = request.getParameter("diagnostico");
            String tratamiento = request.getParameter("tratamiento");
            String observaciones = request.getParameter("observaciones");
            // VERIFICAR QUE LOS CAMPOS OBLIGATORIOS NO ESTEN VACIOS
            if (motivo == null || motivo.trim().isEmpty()
                    || diagnostico == null || diagnostico.trim().isEmpty()
                    || tratamiento == null || tratamiento.trim().isEmpty()) {
                request.setAttribute("idCita", idCita);
                request.setAttribute("error",
                        "Complete el motivo de consulta, diagnóstico y tratamiento.");
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/veterinario/nota.jsp"
                ).forward(request, response);
                return;
            }
            // CREAR LA NOTA VETERINARIA
            NotaVeterinaria nota = new NotaVeterinaria();
            nota.setIdCita(idCita);
            nota.setIdVeterinario(usuario.getIdUsuario());
            nota.setMotivoConsulta(motivo.trim());
            nota.setDiagnostico(diagnostico.trim());
            nota.setTratamiento(tratamiento.trim());
            nota.setObservaciones(observaciones == null ? "" : observaciones.trim());
            // GUARDAR LA NOTA
            boolean registrado = notaDAO.registrar(nota);
            if (registrado) {
                sesion.setAttribute("mensaje",
                        "La nota veterinaria se registro correctamente.");
            } else {
                sesion.setAttribute("error",
                        "No se pudo registrar la nota. "
                        + "Verifique que la cita este en proceso, "
                        + "asignada a usted y que no tenga otra nota.");
            }
            response.sendRedirect(
                    request.getContextPath() + "/agenda-veterinario");
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "El identificador de la cita no es válido.");
        } catch (SQLException e) {
            log("Error al registrar la nota veterinaria.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrio un problema al registrar la nota.");
        }
    }
}
