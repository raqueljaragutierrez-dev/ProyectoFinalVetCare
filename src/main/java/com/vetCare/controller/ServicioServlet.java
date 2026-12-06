package com.vetCare.controller;

import com.vetCare.dao.ServicioDAO;
import com.vetCare.model.Servicio;
import java.io.IOException;
import java.sql.SQLException;
import java.util.List;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "ServicioServlet", urlPatterns = {"/servicios"})//establece q el Servlet responde cuando se vicita la direccion /servicios
public class ServicioServlet extends HttpServlet {
    private final ServicioDAO servicioDAO = new ServicioDAO();
    @Override
    protected void doGet(HttpServletRequest request,
                         HttpServletResponse response)
            throws ServletException, IOException {
        try {
            List<Servicio> servicios = servicioDAO.listarActivos();//solicita al DAO los servicios activos de MySQL
            request.setAttribute("servicios", servicios);//guarda la lista para q la pagina jsp pueda utilizarla
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/servicios/catalogo.jsp").forward(request, response);//forward envia la informacion a catalogo.jsp para mostrarla
        } catch (SQLException e) {log("Error al consultar los servicios.", e);
            request.setAttribute("error",
                    "No fue posible cargar el catálogo de servicios.");
            request.getRequestDispatcher(
                    "/WEB-INF/jsp/servicios/catalogo.jsp" ).forward(request, response);
        }
    }
}
