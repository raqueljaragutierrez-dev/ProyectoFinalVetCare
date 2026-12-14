package com.vetCare.controller;

import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import com.vetCare.model.Usuario;
import com.vetCare.dao.ServicioDAO;
import com.vetCare.dao.CategoriaDAO;
import com.vetCare.model.Servicio;
import java.io.IOException;

@WebServlet(name = "ServicioServlet", urlPatterns = {"/servicios", "/admin/servicios"})//establece q el Servlet responde cuando se vicita la direccion /servicios
public class ServicioServlet extends HttpServlet {

    private final ServicioDAO servicioDAO = new ServicioDAO();
    private final CategoriaDAO categoriaDAO = new CategoriaDAO();

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        // IDENTIFICAR SI SE SOLICITA LA ADMINISTRACION DE SERVICIOS, para evitar un error cuando alguien no tiene sesion
        //para impedir q un cliente acceda directamente a la direccion d administracion escribiendola en el navegador
        if ("/admin/servicios".equals(request.getServletPath())) {
            HttpSession sesion = request.getSession(false);
            if (sesion == null || sesion.getAttribute("usuario") == null) {
                response.sendRedirect(request.getContextPath() + "/login");
                return;
            }
            Usuario usuario = (Usuario) sesion.getAttribute("usuario");
            if (usuario.getIdRol() != 1) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN,
                        "No tienes permiso para administrar servicios.");
                return;
            }
        }
        try {
            // ABRIR EL FORMULARIO PARA REGISTRAR UN NUEVO SERVICIO
            String accion = request.getParameter("accion");
            if ("nuevo".equals(accion)) {
                request.setAttribute("categorias", categoriaDAO.listarActivas());
                request.getRequestDispatcher("/WEB-INF/jsp/servicios/form.jsp")
                        .forward(request, response);
                return;
            }
            // ABRIR EL FORMULARIO PARA EDITAR UN SERVICIO
            if ("editar".equals(accion)) {
                try {
                    int idServicio = Integer.parseInt(request.getParameter("id"));
                    Servicio servicio = servicioDAO.buscarPorId(idServicio);
                    if (servicio == null) {
                        response.sendError(HttpServletResponse.SC_NOT_FOUND,
                                "No se encontró el servicio solicitado.");
                        return;
                    }
                    request.setAttribute("servicio", servicio);
                    request.setAttribute("categorias", categoriaDAO.listarActivas());
                    request.getRequestDispatcher(
                            "/WEB-INF/jsp/servicios/form.jsp")
                            .forward(request, response);
                    return;
                } catch (NumberFormatException e) {
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                            "El identificador del servicio no es válido.");
                    return;
                }
            }
            // MOSTRAR LA LISTA DE SERVICIOS PARA EL ADMINISTRADOR, COMPRUEBA SI EL USUARIO ESTA ENTRANDO A LA RUTA D ADMNISTRACION
            if ("/admin/servicios".equals(request.getServletPath())) {
                List<Servicio> servicios = servicioDAO.listarTodos();
                request.setAttribute("servicios", servicios);
                request.getRequestDispatcher("/WEB-INF/jsp/servicios/administrar.jsp")
                        .forward(request, response);
                return;
            }
            //MOATRAR EL CATAOLOGO PUBLICO DE SERVICIOS
            List<Servicio> servicios = servicioDAO.listarActivos();//solicita al DAO los servicios activos de MySQL
            request.setAttribute("servicios", servicios);//guarda la lista para q la pagina jsp pueda utilizarla
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/servicios/catalogo.jsp").forward(request, response);//forward envia la informacion a catalogo.jsp para mostrarla
        } catch (SQLException e) {
            log("Error al consultar los servicios.", e);
            request.setAttribute("error", "No fue posible cargar el catálogo de servicios.");
            request.getRequestDispatcher("/WEB-INF/jsp/servicios/catalogo.jsp").forward(request, response);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // Verificar que solamente el administrador pueda registrar servicios
        HttpSession sesion = request.getSession(false);
        if (sesion == null || sesion.getAttribute("usuario") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        Usuario usuario = (Usuario) sesion.getAttribute("usuario");
        if (usuario.getIdRol() != 1) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN,
                    "No tienes permiso para administrar servicios.");
            return;
        }
        try {
            // Obtener los datos enviados desde el formulario
            String idServicioTexto = request.getParameter("idServicio");
            String nombre = request.getParameter("nombre");
            String descripcion = request.getParameter("descripcion");
            String idCategoriaTexto = request.getParameter("idCategoria");
            String precioTexto = request.getParameter("precio");
            String duracionTexto = request.getParameter("duracionMinutos");
            String imagen = request.getParameter("imagen");
            // Determinar si es un servicio nuevo o uno que se va a editar
            int idServicio = 0;
            if (idServicioTexto != null && !idServicioTexto.trim().isEmpty()) {
                idServicio = Integer.parseInt(idServicioTexto);
            }
            if (idServicio < 0) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                        "El identificador del servicio no es válido.");
                return;
            }
            // Validar que los campos principales no esten vacios
            if (nombre == null || nombre.trim().isEmpty()
                    || descripcion == null || descripcion.trim().isEmpty()
                    || idCategoriaTexto == null || idCategoriaTexto.isEmpty()
                    || precioTexto == null || precioTexto.isEmpty()
                    || duracionTexto == null || duracionTexto.isEmpty()) {
                mostrarFormulario(request, response,
                        "Todos los campos obligatorios deben completarse.");
                return;
            }
            // Validar que la categoria seleccionada este activa
            int idCategoria = Integer.parseInt(idCategoriaTexto);
            boolean categoriaValida = categoriaDAO.listarActivas().stream().anyMatch(categoria -> categoria.getIdCategoria() == idCategoria);
            if (!categoriaValida) {
                mostrarFormulario(request, response,
                        "La categoria seleccionada no existe o esta inactiva.");
                return;
            }
            // Validar que el precio sea mayor que cero
            java.math.BigDecimal precio = new java.math.BigDecimal(precioTexto);

            if (precio.compareTo(java.math.BigDecimal.ZERO) <= 0) {
                mostrarFormulario(request, response,
                        "El precio del servicio debe ser mayor que cero.");
                return;
            }
            // Validar que la duracion sea mayor que cero
            int duracion = Integer.parseInt(duracionTexto);
            if (duracion <= 0) {
                mostrarFormulario(request, response,
                        "La duracion del servicio debe ser mayor que cero.");
                return;
            }
            // Crear el objeto Servicio
            Servicio servicio = new Servicio();
            servicio.setIdServicio(idServicio);
            servicio.setNombre(nombre.trim());
            servicio.setDescripcion(descripcion.trim());
            servicio.setIdCategoria(Integer.parseInt(idCategoriaTexto));
            servicio.setPrecio(new java.math.BigDecimal(precioTexto));
            servicio.setDuracionMinutos(Integer.parseInt(duracionTexto));
            servicio.setImagen(imagen == null ? "" : imagen.trim());
            // Si el identificador es mayor que cero, actualizar el servicio
            if (idServicio > 0) {
                boolean actualizado = servicioDAO.actualizar(servicio);
                if (!actualizado) {
                    response.sendError(HttpServletResponse.SC_NOT_FOUND,
                            "No se encontró el servicio que desea actualizar.");
                    return;
                }
            } else {
                // Si no tiene identificador, registrar un servicio nuevo
                servicioDAO.registrar(servicio);
            }
            // Regresar al listado de servicios administrados
            response.sendRedirect(request.getContextPath() + "/admin/servicios");
        } catch (NumberFormatException e) {
            mostrarFormulario(request, response,
                    "El precio, la categoria o la duracion tienen un formato incorrecto.");
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible registrar el servicio.");
        }
    }

    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response, String mensaje)
            throws ServletException, IOException {
        try {
            request.setAttribute("error", mensaje);//envia el mensaje error a form.jsp para q pueda mostrarse al administrador
            request.setAttribute("categorias", categoriaDAO.listarActivas());//vuelve a consultar  las categorias activas para q la lista despegable no quede vacia
            request.getRequestDispatcher("/WEB-INF/jsp/servicios/form.jsp")//vuelve a mostrar el formulario sin salir del proceso actual
                    .forward(request, response);
        } catch (SQLException e) {
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                    "No fue posible cargar las categorias.");
        }
    }

}
