package com.vetCare.controller;

import com.vetCare.dao.CitaDAO;
import com.vetCare.model.Cita;
import com.vetCare.model.Usuario;
import com.vetCare.dao.HistorialAccionDAO;
import com.vetCare.model.HistorialAccion;
import com.vetCare.dao.NotificacionDAO;
import com.vetCare.model.Notificacion;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "VeterinarioServlet", urlPatterns = {"/agenda-veterinario"})
public class VeterinarioServlet extends HttpServlet {

    private final CitaDAO citaDAO = new CitaDAO();
    private final HistorialAccionDAO historialDAO = new HistorialAccionDAO();
    private final NotificacionDAO notificacionDAO = new NotificacionDAO();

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
                    "No tiene permisos para consultar la agenda.");
            return;
        }
        try {
            // CONSULTAR LAS CITAS DEL VETERINARIO
            List<Cita> citas = citaDAO.listarPorVeterinario(
                    usuario.getIdUsuario()
            );
            request.setAttribute("citas", citas);
            // MOSTRAR LA AGENDA
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/veterinario/agenda.jsp"
            ).forward(request, response);
        } catch (SQLException e) {
            log("Error al consultar la agenda del veterinario.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrió un problema al consultar la agenda."
            );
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
            // RECIBIR LOS DATOS DEL FORMULARIO
            int idCita = Integer.parseInt(
                    request.getParameter("idCita")
            );
            String accion = request.getParameter("accion");
            boolean actualizado = false;
            // CONFIRMAR O RECHAZAR LA CITA
            if ("confirmar".equals(accion)) {
                actualizado = citaDAO.confirmar(
                        idCita,
                        usuario.getIdUsuario()
                );
            } else if ("rechazar".equals(accion)) {
                actualizado = citaDAO.rechazar(
                        idCita,
                        usuario.getIdUsuario()
                );
                // INICIAR LA ATENCION DE LA CITA
            } else if ("iniciarAtencion".equals(accion)) {
                actualizado = citaDAO.iniciarAtencion(
                        idCita,
                        usuario.getIdUsuario()
                );

            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "La acción solicitada no es válida."
                );
                return;
            }
            // REGISTRAR NOTIFICACION PARA EL CLIENTE
            if (actualizado && ("confirmar".equals(accion) || "rechazar".equals(accion))) {
                int idCliente = citaDAO.obtenerIdClientePorCita(
                        idCita,
                        usuario.getIdUsuario()
                );
                if (idCliente > 0) {
                    Notificacion notificacion = new Notificacion();
                    notificacion.setIdUsuario(idCliente);
                    if ("confirmar".equals(accion)) {
                        notificacion.setTitulo("Cita confirmada");
                        notificacion.setMensaje(
                                "Su cita ha sido confirmada por el veterinario."
                        );
                    } else {
                        notificacion.setTitulo("Cita rechazada");
                        notificacion.setMensaje(
                                "Su cita ha sido rechazada por el veterinario."
                        );
                    }
                    registrarNotificacion(notificacion);
                }
            }
            // REGISTRAR LA ACCION EN EL HISTORIAL
            if (actualizado) {
                String tipoAccion = "";
                String descripcion = "";
                if ("confirmar".equals(accion)) {
                    tipoAccion = "CONFIRMAR_CITA";
                    descripcion = "El veterinario confirmo la cita con ID "
                            + idCita + ".";
                } else if ("rechazar".equals(accion)) {
                    tipoAccion = "RECHAZAR_CITA";
                    descripcion = "El veterinario rechazo la cita con ID "
                            + idCita + ".";
                } else if ("iniciarAtencion".equals(accion)) {
                    tipoAccion = "INICIAR_ATENCION";
                    descripcion = "El veterinario inicio la atención de la cita con ID "
                            + idCita + ".";
                }
                registrarHistorial(
                        usuario.getIdUsuario(),
                        tipoAccion,
                        descripcion
                );
            }
            // MOSTRAR EL RESULTADO
            if (actualizado) {
                request.getSession().setAttribute(
                        "mensaje",
                        "La cita se actualizó correctamente."
                );
            } else {
                request.getSession().setAttribute(
                        "error",
                        "No se pudo actualizar la cita. "
                        + "Verifique que este pendiente y asignada a usted."
                );
            }
            response.sendRedirect(
                    request.getContextPath() + "/agenda-veterinario"
            );
        } catch (NumberFormatException e) {
            response.sendError(
                    HttpServletResponse.SC_BAD_REQUEST,
                    "El identificador de la cita no es válido."
            );
        } catch (SQLException e) {
            log("Error al actualizar el estado de la cita.", e);
            response.sendError(
                    HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrio un problema al actualizar la cita."
            );
        }
    }

    // REGISTRAR UNA ACCION DEL VETERINARIO EN EL HISTORIAL
    private void registrarHistorial(int idVeterinario,
            String tipoAccion, String descripcion) {
        HistorialAccion historial = new HistorialAccion();
        historial.setIdUsuario(idVeterinario);
        historial.setTipoAccion(tipoAccion);
        historial.setDescripcion(descripcion);
        try {
            historialDAO.registrar(historial);
        } catch (SQLException e) {
            log("No fue posible registrar la acción en el historial.", e);
        }
    }
    // REGISTRAR UNA NOTIFICACION
    private void registrarNotificacion(Notificacion notificacion) {
        try {
            notificacionDAO.registrar(notificacion);
        } catch (SQLException e) {
            log("No fue posible registrar la notificación.", e);
        }
    }
}
