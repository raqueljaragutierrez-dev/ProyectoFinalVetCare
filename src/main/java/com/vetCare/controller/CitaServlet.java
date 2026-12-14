package com.vetCare.controller;

import com.vetCare.dao.CitaDAO;
import com.vetCare.dao.DisponibilidadDAO;
import com.vetCare.dao.MascotaDAO;
import com.vetCare.dao.ServicioDAO;
import com.vetCare.dao.UsuarioDAO;
import com.vetCare.model.Cita;
import com.vetCare.model.DetalleCita;
import com.vetCare.model.Mascota;
import com.vetCare.model.Servicio;
import com.vetCare.model.Usuario;
import com.vetCare.model.Disponibilidad;
import com.vetCare.dao.DetalleCitaDAO;
import com.vetCare.dao.HistorialAccionDAO;
import com.vetCare.model.HistorialAccion;
import com.vetCare.dao.NotificacionDAO;
import com.vetCare.model.Notificacion;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.HashSet;
import java.util.Set;
import java.time.DayOfWeek;
import java.io.IOException;
import java.sql.SQLException;
import java.time.Duration;

@WebServlet(name = "CitaServlet", urlPatterns = {"/solicitar-cita", "/consultar-horarios", "/mis-citas", "/modificar-cita"})
public class CitaServlet extends HttpServlet {

    private final CitaDAO citaDAO = new CitaDAO();
    private final MascotaDAO mascotaDAO = new MascotaDAO();
    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    private final DisponibilidadDAO disponibilidadDAO = new DisponibilidadDAO();
    private final DetalleCitaDAO detalleCitaDAO = new DetalleCitaDAO();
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
        // SOLAMENTE LOS CLIENTES PUEDEN SOLICITAR CITAS
        if (usuario.getIdRol() != 3) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para solicitar citas.");
            return;
        }
        Cita cita = null;
        int idCitaExcluir = -1;
        // IDENTIFICAR SI SE ESTA MODIFICANDO UNA CITA
        String idCitaTexto = request.getParameter("idCita");
        if (idCitaTexto != null && !idCitaTexto.isBlank()) {
            try {
                int idCita = Integer.parseInt(idCitaTexto);
                cita = citaDAO.buscarPendientePorCliente(
                        idCita, usuario.getIdUsuario());
                // VERIFICAR QUE LA CITA EXISTA Y PERTENEZCA AL CLIENTE
                if (cita == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "La cita no existe o ya no se puede modificar.");
                    return;
                }
                idCitaExcluir = idCita;
                request.setAttribute("cita", cita);
                request.setAttribute("modoEdicion", true);
                // CARGAR LOS SERVICIOS REGISTRADOS EN LA CITA
                List<DetalleCita> detalles = detalleCitaDAO.listarPorCita(idCita);
                request.setAttribute("detallesCita", detalles);
                // OBTENER LOS IDENTIFICADORES DE LOS SERVICIOS
                Set<Integer> serviciosCita = new HashSet<>();
                for (DetalleCita detalle : detalles) {
                    serviciosCita.add(detalle.getIdServicio());
                }
                request.setAttribute("serviciosCita", serviciosCita);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El identificador de la cita no es válido.");
                return;
            } catch (SQLException e) {
                throw new ServletException(
                        "Error al buscar la cita que se desea modificar.", e);
            }
        }
        ////
        // CONSULTAR LAS CITAS DEL CLIENTE
        if (request.getServletPath().equals("/mis-citas")) {
            try {
                List<Cita> citas = citaDAO.listarPorCliente(usuario.getIdUsuario());
                request.setAttribute("citas", citas);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/citas/mis-citas.jsp")
                        .forward(request, response);
            } catch (SQLException e) {
                throw new ServletException(
                        "Error al consultar las citas del cliente.", e);
            }
            return;
        }
        try {
            // CARGAR LAS MASCOTAS DEL CLIENTE
            request.setAttribute("mascotas",
                    mascotaDAO.listarPorCliente(usuario.getIdUsuario()));
            // CARGAR LOS SERVICIOS ACTIVOS
            request.setAttribute("servicios",
                    servicioDAO.listarActivos());
            // CARGAR LOS VETERINARIOS ACTIVOS
            request.setAttribute("veterinarios",
                    usuarioDAO.listarVeterinarios());
            // OBTENER LOS DATOS PARA CONSULTAR HORARIOS
            String veterinarioTexto = request.getParameter("idVeterinario");
            String fechaTexto = request.getParameter("fecha");
            String[] serviciosSeleccionados
                    = request.getParameterValues("idServicios");
            // SI SE ESTA MODIFICANDO, UTILIZAR LOS DATOS ORIGINALES
            if (cita != null) {
                // UTILIZAR EL VETERINARIO ORIGINAL SI NO SE RECIBIO OTRO
                if (veterinarioTexto == null || veterinarioTexto.isBlank()) {
                    veterinarioTexto = String.valueOf(cita.getIdVeterinario());
                }
                // UTILIZAR LA FECHA ORIGINAL SI NO SE RECIBIO OTRA
                if (fechaTexto == null || fechaTexto.isBlank()) {
                    fechaTexto = cita.getFechaCita().toString();
                }
                // UTILIZAR LOS SERVICIOS ORIGINALES SI NO SE RECIBIERON OTROS
                if (serviciosSeleccionados == null
                        || serviciosSeleccionados.length == 0) {
                    Set<Integer> serviciosOriginales
                            = (Set<Integer>) request.getAttribute("serviciosCita");
                    if (serviciosOriginales != null) {
                        serviciosSeleccionados
                                = new String[serviciosOriginales.size()];
                        int indice = 0;
                        for (Integer idServicio : serviciosOriginales) {
                            serviciosSeleccionados[indice]
                                    = String.valueOf(idServicio);
                            indice++;
                        }
                    }
                }
            }
            // IDENTIFICAR SI EL CLIENTE SOLICITO CONSULTAR HORARIOS
            boolean consultaRealizada
                    = request.getServletPath().equals("/consultar-horarios");
            request.setAttribute("consultaRealizada", consultaRealizada);
            // CALCULAR LOS HORARIOS SI LOS DATOS ESTAN COMPLETOS
            if (veterinarioTexto != null && !veterinarioTexto.isBlank()
                    && fechaTexto != null && !fechaTexto.isBlank()
                    && serviciosSeleccionados != null
                    && serviciosSeleccionados.length > 0) {
                try {
                    int idVeterinario = Integer.parseInt(veterinarioTexto);
                    LocalDate fecha = LocalDate.parse(fechaTexto);
                    if (idVeterinario <= 0 ) {
                        request.setAttribute("error",
                                "Seleccione un veterinario valido.");
                    } else if (fecha.isBefore(LocalDate.now())) {
                        request.setAttribute("error",
                                "No puede consultar horarios para una fecha anterior a la actual.");
                    } else {
                        int duracionTotal = 0;
                        Set<Integer> serviciosRevisados = new HashSet<>();
                        // SUMAR LA DURACION DE LOS SERVICIOS
                        for (String servicioTexto : serviciosSeleccionados) {
                            int idServicio = Integer.parseInt(servicioTexto);
                            if (idServicio <= 0
                                    || !serviciosRevisados.add(idServicio)) {
                                throw new IllegalArgumentException(
                                        "Los servicios seleccionados no son válidos.");
                            }
                            Servicio servicio = servicioDAO.buscarPorId(idServicio);
                            if (servicio == null || !"Activo".equals(servicio.getEstado())) {
                                throw new IllegalArgumentException(
                                        "Uno de los servicios no está disponible.");
                            }
                            duracionTotal += servicio.getDuracionMinutos();
                        }
                        // CALCULAR LOS HORARIOS DISPONIBLES

                        List<LocalTime> horasDisponibles = calcularHorariosDisponibles(
                                idVeterinario,
                                fecha,
                                duracionTotal,//cuando el cliente solicita una cita nueva todavía no existe una cita que debamos excluir.
                                idCitaExcluir //indica que no se excluya ninguna cita.
                        );
                        request.setAttribute("horasDisponibles", horasDisponibles);
                    }
                } catch (NumberFormatException | DateTimeParseException e) {
                    request.setAttribute("error",
                            "Los datos seleccionados no son válidos.");
                }
            }
            // CONSERVAR LOS DATOS SELECCIONADOS
            request.setAttribute("idMascotaSeleccionada",
                    request.getParameter("idMascota"));
            request.setAttribute("idVeterinarioSeleccionado",
                    veterinarioTexto);
            request.setAttribute("fechaSeleccionada",
                    fechaTexto);
            // CONSERVAR LOS SERVICIOS SELECCIONADOS
            Set<Integer> serviciosSeleccionadosSet = new HashSet<>();
            if (serviciosSeleccionados != null) {
                for (String id : serviciosSeleccionados) {
                    try {
                        serviciosSeleccionadosSet.add(Integer.parseInt(id));
                    } catch (NumberFormatException e) {
                    }
                }
            }
            request.setAttribute("serviciosSeleccionadosSet",
                    serviciosSeleccionadosSet);
            // MOSTRAR EL FORMULARIO
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/citas/form.jsp"
            ).forward(request, response);
        } catch (java.sql.SQLException e) {
            throw new ServletException(
                    "Error al cargar los datos para solicitar la cita.", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // IDENTIFICAR SI SE SOLICITARON HORARIOS DISPONIBLES
        if (request.getServletPath().equals("/consultar-horarios")) {
            doGet(request, response);
            return;
        }
        // IDENTIFICADOR DE LA CITA QUE SE DESEA MODIFICAR
        int idCita = 0;
        // PROCESAR LA CANCELACION DE UNA CITA
        if (request.getServletPath().equals("/mis-citas")
                && "cancelar".equals(request.getParameter("accion"))) {
            HttpSession sesion = request.getSession(false);
            // VERIFICAR QUE EL USUARIO HAYA INICIADO SESION
            if (sesion == null || sesion.getAttribute("usuario") == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            Usuario usuario = (Usuario) sesion.getAttribute("usuario");
            // SOLAMENTE LOS CLIENTES PUEDEN CANCELAR CITAS
            if (usuario.getIdRol() != 3) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No tiene permisos para cancelar citas.");
                return;
            }
            // PROCESAR LA CANCELACION
            try {
                int idCitaCancelar = Integer.parseInt(request.getParameter("idCita"));
                // OBTENER LOS DATOS DE LA CITA ANTES DE CANCELARLA
                Cita citaCancelar = citaDAO.buscarPendientePorCliente(
                        idCitaCancelar, usuario.getIdUsuario());
                // CANCELAR LA CITA
                boolean cancelada = citaDAO.cancelar(
                        idCitaCancelar, usuario.getIdUsuario());
                if (cancelada) {
                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "CANCELAR_CITA",
                            "El cliente cancelo la cita con ID " + idCitaCancelar + "."
                    );
                    if (citaCancelar != null) {
                        registrarNotificacion(
                                citaCancelar.getIdVeterinario(),
                                "Cita cancelada",
                                "Un cliente ha cancelado una cita. "
                                + "Revise su agenda para consultar los cambios."
                        );
                    }
                    request.setAttribute("mensaje",
                            "La cita se cancelo correctamente.");
                } else {
                    request.setAttribute("error",
                            "No fue posible cancelar la cita. "
                            + "Verifique que este pendiente y le pertenezca.");
                }
                List<Cita> citas = citaDAO.listarPorCliente(usuario.getIdUsuario());
                request.setAttribute("citas", citas);
                request.getRequestDispatcher(
                        "/WEB-INF/jsp/citas/mis-citas.jsp")
                        .forward(request, response);
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El identificador de la cita no es válido.");
            } catch (SQLException e) {
                throw new ServletException(
                        "Error al cancelar la cita.", e);
            }
            return;
        }
        // VERIFICAR QUE EL CLIENTE HAYA INICIADO SESION
        HttpSession sesionSolicitud = request.getSession(false);
        if (sesionSolicitud == null
                || sesionSolicitud.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesionSolicitud.getAttribute("usuario");
        // SOLAMENTE LOS CLIENTES PUEDEN SOLICITAR CITAS
        if (usuario.getIdRol() != 3) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tiene permisos para solicitar citas.");
            return;
        }
        // IDENTIFICAR Y VALIDAR LA CITA QUE SE DESEA MODIFICAR
        if (request.getServletPath().equals("/modificar-cita")) {
            String idCitaTexto = request.getParameter("idCita");
            try {
                if (idCitaTexto == null || idCitaTexto.isBlank()) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "No se indicó la cita que desea modificar.");
                    return;
                }
                idCita = Integer.parseInt(idCitaTexto);
                if (idCita <= 0) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "El identificador de la cita no es válido.");
                    return;
                }
                // VERIFICAR QUE LA CITA EXISTA, PERTENEZCA AL CLIENTE
                // Y CONTINUE PENDIENTE
                Cita citaExistente = citaDAO.buscarPendientePorCliente(
                        idCita, usuario.getIdUsuario());
                if (citaExistente == null) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "La cita no existe, no le pertenece o ya no está pendiente.");
                    return;
                }
            } catch (NumberFormatException e) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El identificador de la cita no es válido.");
                return;
            } catch (SQLException e) {
                throw new ServletException(
                        "Error al verificar la cita que desea modificar.", e);
            }
        }
        // RECIBIR LOS DATOS DEL FORMULARIO
        String mascotaTexto = request.getParameter("idMascota");
        String veterinarioTexto = request.getParameter("idVeterinario");
        String[] serviciosSeleccionados = request.getParameterValues("idServicios");
        String fechaTexto = request.getParameter("fecha");
        String horaTexto = request.getParameter("horaInicio");
        // VALIDAR QUE NO FALTE NINGUN DATO
        if (mascotaTexto == null || mascotaTexto.isBlank()
                || veterinarioTexto == null || veterinarioTexto.isBlank()
                || serviciosSeleccionados == null || serviciosSeleccionados.length == 0
                || fechaTexto == null || fechaTexto.isBlank()
                || horaTexto == null || horaTexto.isBlank()) {
            request.setAttribute("error",
                    "Debe completar todos los datos y seleccionar al menos un servicio.");
            doGet(request, response);
            return;
        }
        // CONVERTIR LOS DATOS RECIBIDOS
        int idMascota;
        int idVeterinario;
        LocalDate fecha;
        LocalTime horaInicio;
        try {
            idMascota = Integer.parseInt(mascotaTexto);
            idVeterinario = Integer.parseInt(veterinarioTexto);
            fecha = LocalDate.parse(fechaTexto);
            horaInicio = LocalTime.parse(horaTexto);
        } catch (NumberFormatException | DateTimeParseException e) {
            request.setAttribute("error",
                    "Los datos de la mascota, veterinario, fecha u hora no son válidos.");
            doGet(request, response);
            return;
        }
        // VALIDAR QUE LOS IDENTIFICADORES SEAN POSITIVOS
        if (idMascota <= 0 || idVeterinario <= 0) {
            request.setAttribute("error",
                    "Debe seleccionar una mascota y un veterinario válidos.");
            doGet(request, response);
            return;
        }
        // VALIDAR QUE LA FECHA NO SEA ANTERIOR AL DIA ACTUAL
        if (fecha.isBefore(LocalDate.now())) {
            request.setAttribute("error",
                    "No puede solicitar una cita para una fecha anterior a la actual.");
            doGet(request, response);
            return;
        }
        // VERIFICAR QUE LA MASCOTA PERTENEZCA AL CLIENTE
        try {
            Mascota mascota = mascotaDAO.buscarPorId(
                    idMascota, usuario.getIdUsuario());
            if (mascota == null || !"Activo".equals(mascota.getEstado())) {
                request.setAttribute("error",
                        "La mascota seleccionada no existe, no está activa o no le pertenece.");
                doGet(request, response);
                return;
            }
        } catch (SQLException e) {
            throw new ServletException(
                    "Error al verificar la mascota seleccionada.", e);
        }
        // VERIFICAR QUE EL VETERINARIO EXISTA Y ESTE ACTIVO
        try {
            Usuario veterinario = usuarioDAO.buscarPorId(idVeterinario);
            if (veterinario == null || veterinario.getIdRol() != 2
                    || !"Activo".equals(veterinario.getEstado())) {
                request.setAttribute("error",
                        "El veterinario seleccionado no existe o no está activo.");
                doGet(request, response);
                return;
            }
        } catch (SQLException e) {
            throw new ServletException(
                    "Error al verificar el veterinario seleccionado.", e);
        }
        // PREPARAR Y VALIDAR LOS SERVICIOS SELECCIONADOS
        List<DetalleCita> detalles = new ArrayList<>();
        Set<Integer> serviciosRevisados = new HashSet<>();
        try {
            for (String servicioTexto : serviciosSeleccionados) {
                int idServicio = Integer.parseInt(servicioTexto);
                // VALIDAR EL IDENTIFICADOR
                if (idServicio <= 0) {
                    request.setAttribute("error",
                            "Uno de los servicios seleccionados no es válido.");
                    doGet(request, response);
                    return;
                }
                // EVITAR SERVICIOS REPETIDOS
                if (!serviciosRevisados.add(idServicio)) {
                    request.setAttribute("error",
                            "No puede seleccionar el mismo servicio más de una vez.");
                    doGet(request, response);
                    return;
                }
                // BUSCAR EL SERVICIO EN LA BASE DE DATOS
                Servicio servicio = servicioDAO.buscarPorId(idServicio);
                // COMPROBAR QUE EXISTA Y ESTE ACTIVO
                if (servicio == null || !"Activo".equals(servicio.getEstado())) {
                    request.setAttribute("error",
                            "Uno de los servicios seleccionados no existe o no está activo.");
                    doGet(request, response);
                    return;
                }
                // AGREGAR EL SERVICIO A LA LISTA DE DETALLES
                DetalleCita detalle = new DetalleCita();
                detalle.setIdServicio(idServicio);
                detalle.setCantidad(1);
                detalles.add(detalle);
            }
        } catch (NumberFormatException e) {
            request.setAttribute("error",
                    "Los servicios seleccionados contienen datos inválidos.");
            doGet(request, response);
            return;
        } catch (SQLException e) {
            throw new ServletException(
                    "Error al verificar los servicios seleccionados.", e);
        }
        // OBTENER EL DIA DE LA SEMANA DE LA FECHA SELECCIONADA
        String diaSemana;
        switch (fecha.getDayOfWeek()) {
            case MONDAY:
                diaSemana = "Lunes";
                break;
            case TUESDAY:
                diaSemana = "Martes";
                break;
            case WEDNESDAY:
                diaSemana = "Miercoles";
                break;
            case THURSDAY:
                diaSemana = "Jueves";
                break;
            case FRIDAY:
                diaSemana = "Viernes";
                break;
            case SATURDAY:
                diaSemana = "Sabado";
                break;
            default:
                diaSemana = "Domingo";
                break;
        }
        // CONSULTAR EL HORARIO DEL VETERINARIO PARA ESE DIA
        try {
            List<Disponibilidad> horarios
                    = disponibilidadDAO.listarPorVeterinarioYDia(
                            idVeterinario, diaSemana);
            boolean horarioDisponible = false;
            for (Disponibilidad horario : horarios) {
                if (!horaInicio.isBefore(horario.getHoraInicio())
                        && horaInicio.isBefore(horario.getHoraFin())) {

                    horarioDisponible = true;
                    break;
                }
            }
            if (!horarioDisponible) {
                request.setAttribute("error",
                        "El veterinario no tiene disponibilidad para ese día u hora.");
                doGet(request, response);
                return;
            }
        } catch (SQLException e) {
            throw new ServletException(
                    "Error al consultar la disponibilidad del veterinario.", e);
        }
        // REGISTRAR O MODIFICAR LA CITA EN LA BASE DE DATOS
        try {
            Cita cita;
            if (request.getServletPath().equals("/modificar-cita")) {
                cita = citaDAO.actualizar(
                        idCita,
                        usuario.getIdUsuario(),
                        idMascota,
                        idVeterinario,
                        fecha,
                        horaInicio,
                        detalles
                );
            } else {
                cita = citaDAO.registrar(
                        idMascota,
                        idVeterinario,
                        fecha,
                        horaInicio,
                        detalles
                );
            }
            if (cita != null) {
                if (request.getServletPath().equals("/modificar-cita")) {
                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "MODIFICAR_CITA",
                            "El cliente modifico la cita con ID " + idCita + "."
                    );
                    registrarNotificacion(
                            idVeterinario,
                            "Cita modificada",
                            "Un cliente ha modificado una cita. "
                            + "Revise su agenda para consultar los nuevos detalles."
                    );
                } else {

                    registrarHistorial(
                            usuario.getIdUsuario(),
                            "CREAR_CITA",
                            "El cliente solicito una nueva cita con ID "
                            + cita.getIdCita() + "."
                    );
                    registrarNotificacion(
                            idVeterinario,
                            "Nueva cita solicitada",
                            "Un cliente ha solicitado una nueva cita. "
                            + "Revise su agenda para consultar los detalles."
                    );
                }
            }
            // ENVIAR LOS DATOS DE LA CITA A LA CONFIRMACION
            request.setAttribute("cita", cita);
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/citas/confirmacion.jsp")
                    .forward(request, response);
        } catch (SQLException e) {
            request.setAttribute("error",
                    "No fue posible guardar los cambios de la cita. "
                    + "Es posible que el horario ya esté ocupado "
                    + "o que no exista suficiente tiempo disponible.");

            doGet(request, response);
        }
    }

    // CALCULAR LOS HORARIOS DISPONIBLES
    private List<LocalTime> calcularHorariosDisponibles(
            int idVeterinario,
            LocalDate fecha,
            int duracionTotal,
            int idCitaExcluir) throws java.sql.SQLException {
        List<LocalTime> horasDisponibles = new ArrayList<>();
        // OBTENER EL DIA DE LA SEMANA
        String diaSemana;
        switch (fecha.getDayOfWeek()) {
            case MONDAY:
                diaSemana = "Lunes";
                break;
            case TUESDAY:
                diaSemana = "Martes";
                break;
            case WEDNESDAY:
                diaSemana = "Miercoles";
                break;
            case THURSDAY:
                diaSemana = "Jueves";
                break;
            case FRIDAY:
                diaSemana = "Viernes";
                break;
            case SATURDAY:
                diaSemana = "Sabado";
                break;
            default:
                diaSemana = "Domingo";
                break;
        }
        // CONSULTAR EL HORARIO LABORAL
        List<Disponibilidad> horarios
                = disponibilidadDAO.listarPorVeterinarioYDia(
                        idVeterinario, diaSemana
                );
        // CONSULTAR LAS CITAS QUE YA OCUPAN EL HORARIO
        List<Cita> citasOcupadas
                = citaDAO.listarOcupadas(idVeterinario, fecha, idCitaExcluir);
        // REVISAR CADA HORARIO LABORAL
        for (Disponibilidad horario : horarios) {
            LocalTime hora = horario.getHoraInicio();
            // AVANZAR EN INTERVALOS DE 15 MINUTOS
            while (!hora.plusMinutes(duracionTotal)
                    .isAfter(horario.getHoraFin())) {
                LocalTime horaFin = hora.plusMinutes(duracionTotal);
                boolean disponible = true;
                // COMPROBAR QUE NO SE CRUCE CON OTRA CITA
                for (Cita cita : citasOcupadas) {
                    boolean seCruza = hora.isBefore(cita.getHoraFin())
                            && horaFin.isAfter(cita.getHoraInicio());
                    if (seCruza) {
                        disponible = false;
                        break;
                    }
                }
                if (disponible) {
                    horasDisponibles.add(hora);
                }
                hora = hora.plusMinutes(15);
            }
        }
        return horasDisponibles;
    }

    // REGISTRAR UNA NOTIFICACION PARA EL VETERINARIO
    private void registrarNotificacion(int idVeterinario,
            String titulo, String mensaje) {
        Notificacion notificacion = new Notificacion();
        notificacion.setIdUsuario(idVeterinario);
        notificacion.setTitulo(titulo);
        notificacion.setMensaje(mensaje);
        try {
            notificacionDAO.registrar(notificacion);
        } catch (SQLException e) {
            log("No fue posible registrar la notificación para el veterinario.", e);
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
