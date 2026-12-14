package com.vetCare.controller;

import com.vetCare.dao.UsuarioDAO;
import com.vetCare.model.Usuario;
import com.vetCare.dao.HistorialAccionDAO;
import com.vetCare.model.HistorialAccion;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.util.Locale;

@WebServlet(name = "UsuarioServlet", urlPatterns = {"/admin/usuarios"})
public class UsuarioServlet extends HttpServlet {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final HistorialAccionDAO historialDAO = new HistorialAccionDAO();

    // MOSTRAR LA ADMINISTRACION DE USUARIOS
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // COMPROBAR QUE EXISTA UNA SESION
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        // COMPROBAR QUE EL USUARIO SEA ADMINISTRADOR
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        if (usuario.getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tienes permiso para administrar usuarios.");
            return;
        }
        // ABRIR EL FORMULARIO PARA REGISTRAR UN VETERINARIO
        String accion = request.getParameter("accion");
        if ("nuevo".equals(accion)) {
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/usuarios/form.jsp"
            ).forward(request, response);
            return;
        }
        // CARGAR LOS DATOS DEL VETERINARIO PARA EDITAR
        if ("editar".equals(accion)) {
            String id = request.getParameter("idUsuario");
            try {
                int idUsuario = Integer.parseInt(id);
                Usuario veterinario = usuarioDAO.buscarPorId(idUsuario);
                // VERIFICAR QUE EXISTA Y QUE SEA VETERINARIO
                if (veterinario == null || veterinario.getIdRol() != 2) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontro el veterinario solicitado.");
                    return;
                }
                request.setAttribute("veterinario", veterinario);
                request.getRequestDispatcher("/WEB-INF/jsp/usuarios/editar.jsp")
                        .forward(request, response);
                return;
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El identificador del usuario no es válido.");
                return;
            } catch (SQLException e) {
                log("Error al consultar los datos del veterinario.", e);
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "No fue posible consultar los datos del veterinario.");
                return;
            }
        }
        try {
            // CONSULTAR TODOS LOS USUARIOS
            List<Usuario> usuarios = usuarioDAO.listarTodos();
            request.setAttribute("usuarios", usuarios);
            // ABRIR LA PANTALLA DE ADMINISTRACION
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/usuarios/administrar.jsp"
            ).forward(request, response);
        } catch (SQLException e) {
            log("Error al consultar los usuarios.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible cargar los usuarios.");
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // COMPROBAR QUE EXISTA UNA SESION
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        // COMPROBAR QUE EL USUARIO SEA ADMINISTRADOR
        Usuario administrador = (Usuario) sesion.getAttribute("usuario");
        if (administrador.getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tienes permiso para administrar usuarios.");
            return;
        }
        // IDENTIFICAR LA ACCION SOLICITADA
        String accion = request.getParameter("accion");
        // PROCESAR LA ACTUALIZACION DE UN VETERINARIO
        if ("actualizar".equals(accion)) {
            actualizarVeterinario(request, response, administrador);
            return;
        }
        // PROCESAR LA ACTIVACION O DESACTIVACION DE UN USUARIO
        if ("cambiarEstado".equals(accion)) {
            cambiarEstadoUsuario(request, response, administrador);
            return;
        }
        // COMPROBAR SI LA ACCION ES REGISTRAR
        if (!"registrar".equals(accion)) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "La acción solicitada no es válida.");
            return;
        }
        // RECIBIR LOS DATOS DEL FORMULARIO
        String nombreCompleto = request.getParameter("nombreCompleto");
        String identificacion = request.getParameter("identificacion");
        String correo = request.getParameter("correo");
        String telefono = request.getParameter("telefono");
        String contrasena = request.getParameter("contrasena");
        // COMPROBAR QUE TODOS LOS CAMPOS ESTEN COMPLETOS
        if (nombreCompleto == null || identificacion == null
                || correo == null || telefono == null
                || contrasena == null
                || nombreCompleto.isBlank()
                || identificacion.isBlank()
                || correo.isBlank()
                || telefono.isBlank()
                || contrasena.isBlank()) {
            mostrarFormulario(request, response,
                    "Todos los campos son obligatorios.");
            return;
        }
        // LIMPIAR LOS DATOS RECIBIDOS
        nombreCompleto = nombreCompleto.trim();
        identificacion = identificacion.trim();
        correo = correo.trim().toLowerCase(Locale.ROOT);
        telefono = telefono.trim();
        // VALIDAR EL FORMATO DEL CORREO
        if (!correo.matches("^[A-Za-z0-9._%+-]+@vetcare\\.com$")) {
            mostrarFormulario(request, response,
                    "El correo debe tener el dominio @vetcare.com.");
            return;
        }
        // VALIDAR LA LONGITUD DE LA CONTRASEÑA
        if (contrasena.length() < 8) {
            mostrarFormulario(request, response,
                    "La contraseña debe tener al menos 8 caracteres.");
            return;
        }
        try {
            // COMPROBAR SI LA IDENTIFICACION YA EXISTE
            if (usuarioDAO.existeIdentificacion(identificacion)) {
                mostrarFormulario(request, response,
                        "Esta identificación ya esta registrada.");
                return;
            }
            // COMPROBAR SI EL CORREO YA EXISTE
            if (usuarioDAO.existeCorreo(correo)) {
                mostrarFormulario(request, response,
                        "Este correo electrónico ya esta registrado.");
                return;
            }
            // CREAR EL OBJETO USUARIO
            Usuario veterinario = new Usuario();
            veterinario.setNombreCompleto(nombreCompleto);
            veterinario.setIdentificacion(identificacion);
            veterinario.setCorreo(correo);
            veterinario.setTelefono(telefono);
            veterinario.setContrasena(contrasena);
            // REGISTRAR EL VETERINARIO
            boolean registrado = usuarioDAO.registrarVeterinario(veterinario);
            if (registrado) {
                registrarHistorial(
                        administrador.getIdUsuario(),
                        "REGISTRAR_VETERINARIO",
                        "Se registró al veterinario " + nombreCompleto + "."
                );
                response.sendRedirect(
                        request.getContextPath() + "/admin/usuarios?registro=exitoso"
                );
            } else {
                mostrarFormulario(request, response,
                        "No fue posible registrar el veterinario.");
            }
        } catch (SQLException e) {
            log("Error al registrar un veterinario.", e);
            mostrarFormulario(request, response,
                    "Ocurrió un problema al registrar el veterinario.");
        }
    }
    // ACTUALIZAR LOS DATOS DE UN VETERINARIO

    private void actualizarVeterinario(HttpServletRequest request, HttpServletResponse response, Usuario administrador)
            throws ServletException, IOException {
        // RECIBIR LOS DATOS DEL FORMULARIO
        String id = request.getParameter("idUsuario");
        String nombreCompleto = request.getParameter("nombreCompleto");
        String correo = request.getParameter("correo");
        String telefono = request.getParameter("telefono");
        String estado = request.getParameter("estado");
        // COMPROBAR QUE TODOS LOS CAMPOS ESTEN COMPLETOS
        if (id == null || nombreCompleto == null || correo == null
                || telefono == null || estado == null
                || nombreCompleto.isBlank() || correo.isBlank()
                || telefono.isBlank() || estado.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Todos los campos son obligatorios.");
            return;
        }
        try {
            int idUsuario = Integer.parseInt(id);
            // COMPROBAR QUE EL VETERINARIO EXISTA
            Usuario veterinario = usuarioDAO.buscarPorId(idUsuario);
            if (veterinario == null || veterinario.getIdRol() != 2) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "No se encontró el veterinario solicitado.");
                return;
            }
            // LIMPIAR LOS DATOS
            nombreCompleto = nombreCompleto.trim();
            correo = correo.trim().toLowerCase(Locale.ROOT);
            telefono = telefono.trim();
            // VALIDAR EL CORREO
            if (!correo.matches("^[A-Za-z0-9._%+-]+@vetcare\\.com$")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El correo debe tener el dominio @vetcare.com.");
                return;
            }
            // VALIDAR EL ESTADO
            if (!estado.equals("Activo") && !estado.equals("Inactivo")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El estado seleccionado no es válido.");
                return;
            }
            // COMPROBAR SI EL CORREO PERTENECE A OTRO USUARIO
            if (usuarioDAO.existeCorreoOtroUsuario(correo, idUsuario)) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "Este correo electrónico ya esta registrado.");
                return;
            }
            // ACTUALIZAR LOS DATOS DEL VETERINARIO
            veterinario.setNombreCompleto(nombreCompleto);
            veterinario.setCorreo(correo);
            veterinario.setTelefono(telefono);
            veterinario.setEstado(estado);
            boolean actualizado = usuarioDAO.actualizarVeterinario(veterinario);
            if (actualizado) {
                registrarHistorial(
                        administrador.getIdUsuario(),
                        "MODIFICAR_VETERINARIO",
                        "Se modificaron los datos del veterinario "
                        + nombreCompleto + "."
                );
                response.sendRedirect(
                        request.getContextPath() + "/admin/usuarios?actualizacion=exitosa");
            } else {
                response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "No fue posible actualizar el veterinario.");
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "El identificador del usuario no es válido.");
        } catch (SQLException e) {
            log("Error al actualizar los datos del veterinario.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrio un problema al actualizar el veterinario.");
        }
    }

// ACTIVAR O DESACTIVAR VETERINARIOS Y CLIENTES
    private void cambiarEstadoUsuario(HttpServletRequest request, HttpServletResponse response, Usuario administrador)
            throws ServletException, IOException {
        String id = request.getParameter("idUsuario");
        String estado = request.getParameter("estado");
        // COMPROBAR QUE LOS DATOS ESTEN COMPLETOS
        if (id == null || estado == null
                || id.isBlank() || estado.isBlank()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "Faltan datos para cambiar el estado del usuario.");
            return;
        }
        try {
            int idUsuario = Integer.parseInt(id);
            // VALIDAR EL ESTADO SOLICITADO
            if (!estado.equals("Activo") && !estado.equals("Inactivo")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El estado seleccionado no es válido.");
                return;
            }
            // EVITAR QUE EL ADMINISTRADOR SE DESACTIVE A SI MISMO
            if (idUsuario == administrador.getIdUsuario()
                    && estado.equals("Inactivo")) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No puede desactivar su propia cuenta.");
                return;
            }
            // CONSULTAR EL USUARIO
            Usuario usuario = usuarioDAO.buscarPorId(idUsuario);
            if (usuario == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                        "No se encontró el usuario solicitado.");
                return;
            }
            boolean actualizado = false;
            // CAMBIAR ESTADO SEGUN EL ROL
            if (usuario.getIdRol() == 2) {
                actualizado = usuarioDAO.actualizarEstadoVeterinario(
                        idUsuario, estado);
            } else if (usuario.getIdRol() == 3) {
                actualizado = usuarioDAO.actualizarEstadoCliente(
                        idUsuario, estado);
            } else {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "No se puede cambiar el estado de este usuario.");
                return;
            }
            if (actualizado) {
                String tipoAccion;
                if (estado.equals("Activo")) {
                    tipoAccion = "ACTIVAR_USUARIO";
                } else {
                    tipoAccion = "DESACTIVAR_USUARIO";
                }
                registrarHistorial(
                        administrador.getIdUsuario(),
                        tipoAccion,
                        "El administrador cambió el estado del usuario "
                        + usuario.getNombreCompleto()
                        + " a " + estado + "."
                );
                response.sendRedirect(
                        request.getContextPath() + "/admin/usuarios");
            } else {response.sendError(
                        HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                        "No fue posible cambiar el estado del usuario."
                );
            }
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                    "El identificador del usuario no es válido.");
        } catch (SQLException e) {
            log("Error al cambiar el estado del usuario.", e);
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "Ocurrio un problema al cambiar el estado del usuario.");
        }
    }

    // VOLVER A MOSTRAR EL FORMULARIO CUANDO EXISTE UN ERROR
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, String mensaje)
            throws ServletException, IOException {
        request.setAttribute("error", mensaje);
        request.getRequestDispatcher(
                "/WEB-INF/jsp/usuarios/form.jsp"
        ).forward(request, response);
    }

    // REGISTRAR UNA ACCION DEL ADMINISTRADOR EN EL HISTORIAL
    private void registrarHistorial(int idAdministrador,
            String tipoAccion, String descripcion) {
        HistorialAccion historial = new HistorialAccion();
        historial.setIdUsuario(idAdministrador);
        historial.setTipoAccion(tipoAccion);
        historial.setDescripcion(descripcion);
        try {
            historialDAO.registrar(historial);
        } catch (SQLException e) {
            log("No fue posible registrar la acción en el historial.", e);
        }
    }
}
