package com.vetCare.controller;

import com.vetCare.dao.UsuarioDAO;
import com.vetCare.model.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.mindrot.jbcrypt.BCrypt;

@WebServlet(name = "LoginServlet", urlPatterns = {"/login"})
public class LoginServlet extends HttpServlet {
    // DAO encargado de buscar los usuarios
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    // Muestra el formulario de inicio de sesión
    @Override
    protected void doGet(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/WEB-INF/jsp/autenticacion/login.jsp").forward(request, response);
    }
    // Procesa los datos del inicio de sesión
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // Recibe los datos del formulario
        String correo = request.getParameter("correo");
        String contrasena = request.getParameter("contrasena");
        // Comprueba que los campos no estén vacíos
        if (correo == null || contrasena == null
                || correo.isBlank() || contrasena.isEmpty()) {
            request.setAttribute("error",
                    "Debes ingresar el correo y la contraseña.");
            mostrarFormulario(request, response);
            return;
        }
        // Normaliza el correo electrónico
        correo = correo.trim().toLowerCase(Locale.ROOT);
        try {
            // Busca al usuario por su correo
            Usuario usuario = usuarioDAO.buscarPorCorreo(correo);
            // Comprueba que el usuario exista y este activo
            if (usuario == null
                    || usuario.getEstado() == null
                    || !usuario.getEstado().equalsIgnoreCase("Activo")) {
                request.setAttribute("error",
                        "El correo o la contraseña son incorrectos.");
                mostrarFormulario(request, response);
                return;
            }
            // Comprueba la contraseña utilizando BCrypt
            boolean contrasenaCorrecta;
            try {
                contrasenaCorrecta = BCrypt.checkpw(
                        contrasena,
                        usuario.getContrasena()
                );
            } catch (IllegalArgumentException e) {
                contrasenaCorrecta = false;
            }
            if (!contrasenaCorrecta) {
                request.setAttribute("error",
                        "El correo o la contraseña son incorrectos.");
                mostrarFormulario(request, response);
                return;
            }
            // Crea la sesión del usuario
            HttpSession sesion = request.getSession(true);
            // Cambia el identificador de sesión por seguridad
            request.changeSessionId();
            // Guarda los datos necesarios del usuario en la sesión
            sesion.setAttribute("usuario", usuario);
            sesion.setAttribute("idRol", usuario.getIdRol());
            // Establece el tiempo máximo de inactividad: 30 minutos
            sesion.setMaxInactiveInterval(30 * 60);
            // Redirige temporalmente a la página principal
            response.sendRedirect(
                    request.getContextPath() + "/index.jsp"
            );

        } catch (SQLException e) {
            // Registra el error para revisarlo en el servidor
            log("Error al iniciar sesión.", e);
            request.setAttribute("error",
                    "Ocurrió un problema al iniciar sesión. "
                    + "Inténtalo nuevamente.");
            mostrarFormulario(request, response);
        }
    }
    // Vuelve a mostrar el formulario cuando ocurre un error
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/WEB-INF/jsp/autenticacion/login.jsp" ).forward(request, response);
    }
}
