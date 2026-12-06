package com.vetCare.controller;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

@WebServlet(name = "LogoutServlet", urlPatterns = {"/logout"})
public class LogoutServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request,HttpServletResponse response)
            throws ServletException, IOException {
        // Obtiene la sesión actual, si existe.
        HttpSession sesion = request.getSession(false);//getSession(false) busca si el usuario tiene una sesion activa, sin crear una nueva
        // Si existe la invalida y cierra la sesión.
        if (sesion != null) {
            sesion.invalidate();//invalidate()destruye la sesion y elimina los datos asociados,como el usuario q habia iniciado sesion
        }
        // Regresa al inicio de VetCare.
        response.sendRedirect(//devuelve al usuario a la pagina principal
                request.getContextPath() + "/index.jsp"
        );
    }
}
