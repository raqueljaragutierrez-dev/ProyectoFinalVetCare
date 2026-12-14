<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>
<div class="d-flex justify-content-between align-items-center mb-4">
    <div>
        <h2>Mis mascotas</h2>
        <p class="text-muted">
            Aquí puedes consultar y administrar tus mascotas registradas.
        </p>
    </div>
    <a href="${pageContext.request.contextPath}/mis-mascotas?accion=nuevo"
       class="btn btn-primary">
        Registrar mascota
    </a>
    <a href="${pageContext.request.contextPath}/mis-mascotas?accion=inactivas"
       class="btn btn-success">
        Ver mascotas inactivas
    </a>
</div>
<c:choose>
    <c:when test="${empty mascotas}">
        <div class="alert alert-info">
            Todavia no tienes mascotas registradas.
        </div>
    </c:when>
    <c:otherwise>
        <div class="row g-3">
            <c:forEach var="mascota" items="${mascotas}">
                <div class="col-md-6 col-lg-4">
                    <div class="card h-100 shadow-sm">
                        <div class="card-body">
                            <h5 class="card-title">
                                <c:out value="${mascota.nombre}"/>
                            </h5>
                            <p class="card-text mb-1">
                                <strong>Especie:</strong>
                                <c:out value="${mascota.especie}"/>
                            </p>
                            <p class="card-text mb-1">
                                <strong>Raza:</strong>
                                <c:out value="${mascota.raza}"/>
                            </p>
                            <p class="card-text mb-1">
                                <strong>Sexo:</strong>
                                <c:out value="${mascota.sexo}"/>
                            </p>
                            <p class="card-text mb-1">
                                <strong>Fecha de nacimiento:</strong>
                                <c:out value="${mascota.fechaNacimiento}"/>
                            </p>
                            <p class="card-text mb-1">
                                <strong>Peso:</strong>
                                <c:out value="${mascota.peso}"/> kg
                            </p>
                            <p class="card-text mb-1">
                                <strong>Estado:</strong>
                                <c:out value="${mascota.estado}"/>
                            </p>
                            <p class="card-text">
                                <strong>Observaciones:</strong>
                                <c:out value="${mascota.observaciones}"/>
                            </p>
                            <div class="mt-3">
                                <a href="${pageContext.request.contextPath}/mis-mascotas?accion=editar&id=${mascota.idMascota}"
                                   class="btn btn-outline-primary btn-sm">
                                    Editar
                                </a>
                                <form action="${pageContext.request.contextPath}/mis-mascotas"
                                      method="POST"
                                      class="d-inline">
                                    <input type="hidden" name="accion" value="desactivar">
                                    <input type="hidden" name="idMascota" value="${mascota.idMascota}">
                                    <button type="submit" class="btn btn-outline-danger btn-sm">
                                        Desactivar
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </div>
            </c:forEach>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>
