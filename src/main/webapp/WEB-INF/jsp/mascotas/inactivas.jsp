
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>

<div class="container mt-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Mascotas inactivas</h2>
        <a href="${pageContext.request.contextPath}/mis-mascotas"
           class="btn btn-outline-secondary">
            Volver a mis mascotas
        </a>
    </div>
    <c:choose>
        <c:when test="${empty mascotasInactivas}">
            <div class="alert alert-info">
                No tienes mascotas inactivas.
            </div>
        </c:when>
        <c:otherwise>
            <div class="row">
                <c:forEach var="mascota" items="${mascotasInactivas}">
                    <div class="col-md-6 col-lg-4 mb-4">
                        <div class="card h-100">
                            <div class="card-body">
                                <h5 class="card-title">
                                    <c:out value="${mascota.nombre}" />
                                </h5>
                                <p class="card-text">
                                    <strong>Especie:</strong>
                                    <c:out value="${mascota.especie}" />
                                    <br>
                                    <strong>Raza:</strong>
                                    <c:out value="${mascota.raza}" />
                                    <br>
                                    <strong>Estado:</strong>
                                    Inactiva
                                </p>
                                <form action="${pageContext.request.contextPath}/mis-mascotas"
                                      method="post">
                                    <input type="hidden"
                                           name="accion"
                                           value="activar">
                                    <input type="hidden"
                                           name="idMascota"
                                           value="${mascota.idMascota}">
                                    <button type="submit"
                                            class="btn btn-success">
                                        Activar mascota
                                    </button>
                                </form>
                            </div>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>
<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>