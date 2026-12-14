package com.vetCare.controller;

import com.vetCare.dao.MascotaDAO;
import com.vetCare.model.Mascota;
import com.vetCare.model.Usuario;
import com.vetCare.dao.HistorialAccionDAO;
import com.vetCare.model.HistorialAccion;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import java.time.format.DateTimeParseException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "MascotaServlet", urlPatterns = {"/mis-mascotas"})
public class MascotaServlet extends HttpServlet {

    private final MascotaDAO mascotaDAO = new MascotaDAO();
    private final HistorialAccionDAO historialDAO = new HistorialAccionDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // Verificar que exista una sesión
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        // Obtener el usuario que inicio sesion
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        // Verificar que sea un cliente
        if (usuario.getIdRol() != 3) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tienes permiso para acceder a tus mascotas.");
            return;
        }
        try {
            // Comprobar si el cliente desea abrir el formulario
            String accion = request.getParameter("accion");
            if ("inactivas".equals(accion)) {
                List<Mascota> mascotas = mascotaDAO.listarInactivasPorCliente(
                        usuario.getIdUsuario()
                );
                request.setAttribute("mascotasInactivas", mascotas);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/mascotas/inactivas.jsp"
                ).forward(request, response);
                return;
            }
            if ("nuevo".equals(accion)) {
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/mascotas/form.jsp")
                        .forward(request, response);
                return;
            }
            if ("editar".equals(accion)) {
                int idMascota = Integer.parseInt(request.getParameter("id"));
                Mascota mascota = mascotaDAO.buscarPorId(idMascota, usuario.getIdUsuario());
                if (mascota == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontro la mascota.");
                    return;
                }
                request.setAttribute("mascota", mascota);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/mascotas/form.jsp"
                ).forward(request, response);
                return;
            }
            // Consultar las mascotas del cliente
            List<Mascota> mascotas = mascotaDAO.listarPorCliente(usuario.getIdUsuario());
            // Enviar la lista a la pagina JSP
            request.setAttribute("mascotas", mascotas);
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/mascotas/listar.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible consultar las mascotas.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        if (usuario.getIdRol() != 3) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para realizar esta acción.");
            return;
        }
        String accion = request.getParameter("accion");
        try {
            if ("desactivar".equals(accion)) {
                int idMascota = Integer.parseInt(
                        request.getParameter("idMascota")
                );
                boolean desactivada = mascotaDAO.desactivar(idMascota,
                        usuario.getIdUsuario()
                );
                if (desactivada) {
                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "DESACTIVAR_MASCOTA",
                            "El cliente desactivo a su mascota con ID " + idMascota + "."
                    );
                    response.sendRedirect(
                            request.getContextPath() + "/mis-mascotas?desactivacion=exitosa"
                    );

                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No fue posible desactivar la mascota."
                    );
                }
                return;
            }
            if ("activar".equals(accion)) {
                int idMascota = Integer.parseInt(
                        request.getParameter("idMascota")
                );
                boolean activada = mascotaDAO.activar(
                        idMascota,
                        usuario.getIdUsuario()
                );
                if (activada) {
                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "ACTIVAR_MASCOTA",
                            "El cliente activo nuevamente a su mascota con ID " + idMascota + "."
                    );
                    response.sendRedirect(
                            request.getContextPath() + "/mis-mascotas"
                    );

                } else {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No fue posible activar la mascota."
                    );
                }
                return;
            }
            //OBTENER DATOS DEL FORMULARIO
            String nombre = request.getParameter("nombre");
            String especie = request.getParameter("especie");
            String raza = request.getParameter("raza");
            String fechaNacimiento = request.getParameter("fechaNacimiento");
            String sexo = request.getParameter("sexo");
            String peso = request.getParameter("peso");
            String observaciones = request.getParameter("observaciones");
            //VALIDAR CAMPOS OBLIGATORIOS
            if (nombre == null || nombre.trim().isEmpty()
                    || especie == null || especie.trim().isEmpty()
                    || raza == null || raza.trim().isEmpty()) {
                request.setAttribute("error",
                        "Complete los campos obligatorios.");
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/mascotas/form.jsp"
                ).forward(request, response);
                return;
            }
            // CREAR OBJETO MASCOTA
            Mascota mascota = new Mascota();
            mascota.setIdCliente(usuario.getIdUsuario());
            mascota.setNombre(nombre.trim());
            mascota.setEspecie(especie);
            mascota.setRaza(raza.trim());
            // GUARDAR SEXO
            mascota.setSexo(
                    sexo == null || sexo.isEmpty() ? null : sexo
            );
            // GUARDAR OBSERVACIONES
            mascota.setObservaciones(observaciones == null || observaciones.trim().isEmpty()
                    ? null : observaciones.trim()
            );
            // GUARDAR PESO
            if (peso != null && !peso.isEmpty()) {
                java.math.BigDecimal pesoDecimal
                        = new java.math.BigDecimal(peso);

                mascota.setPeso(pesoDecimal);
            }
            // GUARDAR FECHA DE NACIMIENTO
            if (fechaNacimiento != null && !fechaNacimiento.isEmpty()) {
                java.time.LocalDate fecha
                        = java.time.LocalDate.parse(fechaNacimiento);
                mascota.setFechaNacimiento(fecha);
            }
            // VALIDAR PESO
            if (mascota.getPeso() != null
                    && mascota.getPeso().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                request.setAttribute("mascota", mascota);
                request.setAttribute("error",
                        "El peso debe ser mayor que cero.");
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/mascotas/form.jsp"
                ).forward(request, response);
                return;
            }
            // VALIDAR FECHA
            if (mascota.getFechaNacimiento() != null
                    && mascota.getFechaNacimiento().isAfter(java.time.LocalDate.now())) {
                request.setAttribute("mascota", mascota);
                request.setAttribute("error",
                        "La fecha de nacimiento no puede ser futura.");
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/mascotas/form.jsp"
                ).forward(request, response);
                return;
            }
            //REGISTRAR MASCOTA
            if ("registrar".equals(accion)) {
                boolean registrado = mascotaDAO.registrar(mascota);
                if (registrado) {
                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "REGISTRAR_MASCOTA",
                            "El cliente registro a su mascota: " + mascota.getNombre() + "."
                    );
                    response.sendRedirect(
                            request.getContextPath()
                            + "/mis-mascotas?registro=exitoso"
                    );
                } else {
                    request.setAttribute("error",
                            "No fue posible registrar la mascota.");
                    request.getRequestDispatcher(
                            "/WEB-INF/jsp/mascotas/form.jsp"
                    ).forward(request, response);
                }
                //ACTUALIZAR MASCOTA
            } else if ("actualizar".equals(accion)) {
                int idMascota = Integer.parseInt(
                        request.getParameter("idMascota")
                );
                mascota.setIdMascota(idMascota);
                boolean actualizado = mascotaDAO.actualizar(mascota);
                if (actualizado) {
                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "MODIFICAR_MASCOTA",
                            "El cliente modifico los datos de su mascota: " + mascota.getNombre() + "."
                    );
                    response.sendRedirect(
                            request.getContextPath()
                            + "/mis-mascotas?actualizacion=exitosa"
                    );
                } else {
                    request.setAttribute("error",
                            "No fue posible actualizar la mascota.");
                    request.setAttribute("mascota", mascota);
                    request.getRequestDispatcher(
                            "/WEB-INF/jsp/mascotas/form.jsp"
                    ).forward(request, response);
                }
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Acción no válida.");
            }
        } catch (NumberFormatException | DateTimeParseException e) {
            request.setAttribute("error",
                    "Verifique que los datos numéricos y la fecha sean correctos.");
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/mascotas/form.jsp"
            ).forward(request, response);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible guardar los datos de la mascota.");
        }
    }

    private void registrarHistorial(int idCliente,
            String tipoAccion, String descripcion) {
        HistorialAccion historial = new HistorialAccion();
        historial.setIdUsuario(idCliente);
        historial.setTipoAccion(tipoAccion);
        historial.setDescripcion(descripcion);
        try {
            historialDAO.registrar(historial);
        } catch (SQLException e) {
            log("No fue posible registrar la acción en el historial.", e);
        }
    }
}
