package com.vetCare.controller;

import com.vetCare.dao.UsuarioDAO;
import com.vetCare.model.Usuario;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Locale;
import java.util.regex.Pattern;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet(name = "RegistroServlet", urlPatterns = {"/registro"})//conecta al servlet con la direccion /registro 
public class RegistroServlet extends HttpServlet {

    // DAO encargado de las operaciones con la tabla usuarios
    private final UsuarioDAO usuarioDAO = new UsuarioDAO();
    // Valida que la contraseña tenga al menos 8 caracteres,
    // una letra y un número
    private static final Pattern PATRON_CONTRASENA = Pattern.compile("(?=.*\\p{L})(?=.*\\d).{8,}");
    private static final Pattern PATRON_CORREO_CLIENTE = Pattern.compile("^[A-Za-z0-9._%+-]+@email\\.com$");
    // Muestra el formulario de registro
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.getRequestDispatcher(
                "/WEB-INF/jsp/autenticacion/registro.jsp"
        ).forward(request, response);
    }
    // Procesa los datos enviados desde el formulario
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        // Recibe los datos del formulario
        String nombreCompleto = request.getParameter("nombreCompleto");
        String identificacion = request.getParameter("identificacion");
        String correo = request.getParameter("correo");
        String telefono = request.getParameter("telefono");
        String contrasena = request.getParameter("contrasena");
        String confirmarContrasena
                = request.getParameter("confirmarContrasena");
        // Comprueba que los campos no estén vacíos
        if (nombreCompleto == null || identificacion == null
                || correo == null || telefono == null
                || contrasena == null || confirmarContrasena == null
                || nombreCompleto.isBlank()
                || identificacion.isBlank()
                || correo.isBlank()
                || telefono.isBlank()
                || contrasena.isEmpty()
                || confirmarContrasena.isEmpty()) {
            request.setAttribute("error", "Todos los campos son obligatorios.");
            mostrarFormulario(request, response);
            return;
        }
        // Elimina espacios innecesarios de los datos
        nombreCompleto = nombreCompleto.trim();
        identificacion = identificacion.trim();
        correo = correo.trim().toLowerCase(Locale.ROOT);
        telefono = telefono.trim();
        if (!PATRON_CORREO_CLIENTE.matcher(correo).matches()) {
            request.setAttribute("error",
                    "Los clientes deben utilizar un correo terminado en @email.com.");
            mostrarFormulario(request, response);
            return;
        }
        // Comprueba que las contraseñas coincidan
        if (!contrasena.equals(confirmarContrasena)) {
            request.setAttribute("error",
                    "Las contraseñas no coinciden.");
            mostrarFormulario(request, response);
            return;
        }
        // Valida la seguridad de la contraseña
        if (!PATRON_CONTRASENA.matcher(contrasena).matches()) {
            request.setAttribute("error",
                    "La contraseña debe tener al menos 8 caracteres, "
                    + "incluyendo letras y números.");
            mostrarFormulario(request, response);
            return;
        }
        try {
            // Comprueba si la identificación ya está registrada
            if (usuarioDAO.existeIdentificacion(identificacion)) {
                request.setAttribute("error",
                        "Esta identificación ya está registrada.");
                mostrarFormulario(request, response);
                return;
            }
            // Comprueba si el correo ya está registrado
            if (usuarioDAO.existeCorreo(correo)) {
                request.setAttribute("error",
                        "Este correo electrónico ya está registrado.");
                mostrarFormulario(request, response);
                return;
            }
            // Crea el objeto Usuario con los datos recibidos
            Usuario usuario = new Usuario();

            usuario.setNombreCompleto(nombreCompleto);
            usuario.setIdentificacion(identificacion);
            usuario.setCorreo(correo);
            usuario.setTelefono(telefono);
            usuario.setContrasena(contrasena);
            // Registra el usuario mediante el DAO
            boolean registrado = usuarioDAO.registrar(usuario);
            if (registrado) {
                request.setAttribute("mensaje",
                        "¡Tu cuenta se creó correctamente! "
                        + "Ya puedes iniciar sesión.");
            } else {
                request.setAttribute("error",
                        "No fue posible crear la cuenta.");
            }

        } catch (SQLException e) {
            // Evita mostrar detalles internos de la base de datos
            log("Error al registrar un usuario.", e);
            request.setAttribute("error",
                    "Ocurrió un problema al registrar la cuenta. "
                    + "Inténtalo nuevamente.");
        }
        mostrarFormulario(request, response);
    }

    // Vuelve a mostrar el formulario con el mensaje correspondiente
    private void mostrarFormulario(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.getRequestDispatcher(
                "/WEB-INF/jsp/autenticacion/registro.jsp").forward(request, response);
    }
}
