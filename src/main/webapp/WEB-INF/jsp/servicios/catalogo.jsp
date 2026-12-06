<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>

<div class="container py-4">

    <div class="text-center mb-5">
        <h1 class="fw-bold">Nuestros servicios</h1>
        <p class="text-muted">Conoce los servicios que ofrecemos para cuidar la salud y el bienestar de tus mascotas.</p>
    </div>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <div class="row g-4">
        <c:forEach var="servicio" items="${servicios}"><%--c:forEach recorre la lista d servicios q envio el Servlet--%>
            <div class="col-md-6 col-lg-4">
                <div class="card h-100 shadow-sm">
                    <c:if test="${not empty servicio.imagen}">
                        <img src="${pageContext.request.contextPath}/imagenes/servicios/${servicio.imagen}"
                             class="card-img-top"
                             alt="Imagen de ${servicio.nombre}"<%--obtiene el nombre d cada servicio--%>
                             style="height: 200px; object-fit: cover;">
                    </c:if>
                    <div class="card-body d-flex flex-column">
                        <h5 class="card-title fw-bold">
                            <c:out value="${servicio.nombre}"/>
                        </h5>
                        <p class="card-text text-muted">
                            <c:out value="${servicio.descripcion}"/>
                        </p>
                        <p class="mb-2">
                            <strong>Precio:</strong>
                            ₡<c:out value="${servicio.precio}"/>
                        </p>
                        <p class="mb-3">
                            <strong>Duración:</strong>
                            <c:out value="${servicio.duracionMinutos}"/> minutos<%--muestra cuanto dura--%>
                        </p>
                        <a href="${pageContext.request.contextPath}/solicitar-cita"
                           class="btn btn-vetcare mt-auto">
                            Solicitar una cita
                        </a>

                    </div>
                </div>

            </div>

        </c:forEach>

    </div>

    <c:if test="${empty servicios and empty error}">
        <div class="alert alert-info text-center mt-4">
            Actualmente no hay servicios disponibles.
        </div>
    </c:if>

</div>

<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>
