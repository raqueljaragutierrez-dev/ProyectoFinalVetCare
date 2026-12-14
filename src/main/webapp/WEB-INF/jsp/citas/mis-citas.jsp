<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-5 mb-5">
    <h2 class="mb-4">Mis citas</h2>
    <p class="text-muted">
        Aquí puede consultar las citas que ha solicitado para sus mascotas.
    </p>
    <c:if test="${not empty mensaje}">
        <div class="alert alert-success">
            <c:out value="${mensaje}"/>
        </div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <c:choose>
        <c:when test="${not empty citas}">
            <div class="table-responsive">
                <table class="table table-bordered table-striped align-middle">
                    <thead class="table-primary">
                        <tr>
                            <th>Código</th>
                            <th>Mascota</th>
                            <th>Veterinario</th>
                            <th>Fecha</th>
                            <th>Hora de inicio</th>
                            <th>Hora de finalización</th>
                            <th>Total</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cita" items="${citas}">
                            <tr>
                                <td><c:out value="${cita.codigoCita}"/></td>
                                <td><c:out value="${cita.nombreMascota}"/></td>
                                <td><c:out value="${cita.nombreVeterinario}"/></td>
                                <td><c:out value="${cita.fechaCita}"/></td>
                                <td><c:out value="${cita.horaInicio}"/></td>
                                <td><c:out value="${cita.horaFin}"/></td>
                                <td>₡<c:out value="${cita.total}"/></td>
                                <td><c:out value="${cita.estado}"/></td>
                                <td>
                                    <c:if test="${cita.estado == 'Pendiente'}">
                                        <a href="${pageContext.request.contextPath}/modificar-cita?idCita=${cita.idCita}"
                                           class="btn btn-warning btn-sm mb-1">
                                            Modificar
                                        </a>
                                        <form action="${pageContext.request.contextPath}/mis-citas"
                                              method="POST">
                                            <input type="hidden" name="accion" value="cancelar">
                                            <input type="hidden" name="idCita"
                                                   value="${cita.idCita}">
                                            <button type="submit" class="btn btn-danger btn-sm">
                                                Cancelar
                                            </button>
                                        </form>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:when>
        <c:otherwise>
            <div class="alert alert-info">
                Todavia no tiene citas registradas.
            </div>
        </c:otherwise>
    </c:choose>
    <a href="${pageContext.request.contextPath}/solicitar-cita"
       class="btn btn-primary mt-3">
        Solicitar una cita
    </a>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
