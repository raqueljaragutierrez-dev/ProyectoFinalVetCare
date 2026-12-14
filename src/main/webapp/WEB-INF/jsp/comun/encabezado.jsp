
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<!doctype html>
<html lang="es">
    <head>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1">
        <title>VetCare</title>
        <!-- TIPOGRAFIAS DE GOOGLE FONTS -->
        <link rel="preconnect" href="https://fonts.googleapis.com">
        <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
        <link href="https://fonts.googleapis.com/css2?family=Open+Sans:wght@400;600&family=Roboto:wght@500;700&display=swap"
              rel="stylesheet">
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css">
        <!-- BIBLIOTECA DE ICONOS DE BOOTSTRAP -->
        <link rel="stylesheet"
              href="https://cdn.jsdelivr.net/npm/bootstrap-icons@1.11.3/font/bootstrap-icons.min.css">
        <link rel="stylesheet"
              href="${pageContext.request.contextPath}/css/estilos.css">
    </head>
    <body class="bg-light">
        <nav class="navbar navbar-expand-lg navbar-dark mb-4"
             style="background-color: #0B2545;">
            <div class="container">
                <a class="navbar-brand d-flex align-items-center"
                   href="${pageContext.request.contextPath}/">
                    <img src="${pageContext.request.contextPath}/imagenes/logoVetCare.jpg"
                         alt="Logotipo de VetCare"
                         width="50"
                         height="50"
                         class="me-2">
                    <span>VetCare</span>
                </a>
                <ul class="navbar-nav me-auto">
                    <li class="nav-item">
                        <a class="nav-link" href="${pageContext.request.contextPath}/">Inicio</a>
                    </li>
                    <li class="nav-item">
                        <a class="nav-link"href="${pageContext.request.contextPath}/servicios">Servicios</a>
                    </li>
                    <%-- OPCIONES EXCLUSIVAS DEL VETERINARIO --%>
                    <c:if test="${sessionScope.usuario.idRol == 2}">
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/agenda-veterinario">
                                Agenda
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/notificaciones">
                                Notificaciones
                            </a>
                        </li>
                    </c:if>
                    <%-- OPCIONES EXCLUSIVAS DEL CLIENTE --%>
                    <c:if test="${sessionScope.usuario.idRol == 3}">
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/mis-mascotas">
                                Mis mascotas
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/mis-citas">
                                Mis citas
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/notificaciones">
                                Notificaciones
                            </a>
                        </li>
                    </c:if>
                    <%-- Opciones exclusivas del administrador --%>
                    <c:if test="${sessionScope.usuario.idRol == 1}">
                        <li class="nav-item">
                            <a class="nav-link"href="${pageContext.request.contextPath}/admin/servicios">
                                Administrar servicios
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link" href="${pageContext.request.contextPath}/categorias">
                                Categorías
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/admin/usuarios">
                                Administrar usuarios
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/admin/historial">
                                Historial de acciones
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/admin/disponibilidad">
                                Horario de Veterinarios
                            </a>
                        </li>
                        <li class="nav-item">
                            <a class="nav-link"
                               href="${pageContext.request.contextPath}/admin/reportes">
                                Reportes
                            </a>
                        </li>
                    </c:if>
                </ul>
                <ul class="navbar-nav align-items-lg-center">
                    <c:choose>
                        <%-- Opciones para usuarios que iniciaron sesión --%>
                        <c:when test="${not empty sessionScope.usuario}">
                            <li class="nav-item">
                                <span class="nav-link">
                                    Hola, <c:out value="${sessionScope.usuario.nombreCompleto}"/><%--obtiene el nombre completo dl usuario guardado--%>
                                </span>
                            </li>

                            <li class="nav-item"><%--este formulario envia la solicitud al LogoutServlet para cerrar la sesion--%>
                                <form action="${pageContext.request.contextPath}/logout" 
                                      method="POST"
                                      class="m-0">
                                    <button type="submit"class="nav-link btn btn-link">Cerrar sesión</button>
                                </form>
                            </li>
                        </c:when><%--comprueba si existe un usuario en la sesion--%>
                        <%-- Muestra las opciones para visitantes q no han iniciado sesión --%>
                        <c:otherwise>
                            <li class="nav-item">
                                <a class="nav-link"
                                   href="${pageContext.request.contextPath}/registro"> Registrarse</a>
                            </li>
                            <li class="nav-item">
                                <a class="nav-link"
                                   href="${pageContext.request.contextPath}/login">
                                    Iniciar sesión
                                </a>
                            </li>
                        </c:otherwise>
                    </c:choose>
                </ul>
            </div>
        </nav>
        <main class="container">

