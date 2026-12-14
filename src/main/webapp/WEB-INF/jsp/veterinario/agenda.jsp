
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <h2 class="mb-4">Agenda de citas</h2>
    <c:if test="${not empty sessionScope.mensaje}">
        <div class="alert alert-success">
            ${sessionScope.mensaje}
        </div>
        <c:remove var="mensaje" scope="session"/>
    </c:if>
    <c:if test="${not empty sessionScope.error}">
        <div class="alert alert-danger">
            ${sessionScope.error}
        </div>
        <c:remove var="error" scope="session"/>
    </c:if>
    <p class="text-muted">
        Consulte las citas que tiene asignadas.
    </p>
    <c:choose>
        <c:when test="${empty citas}">
            <div class="alert alert-info">
                No tiene citas asignadas por el momento.
            </div>
        </c:when>
        <c:otherwise>
            <div class="table-responsive">
                <table class="table table-bordered table-striped align-middle">
                    <thead class="table-dark">
                        <tr>
                            <th>Código</th>
                            <th>Mascota</th>
                            <th>Cliente</th>
                            <th>Fecha</th>
                            <th>Hora inicio</th>
                            <th>Hora fin</th>
                            <th>Estado</th>
                            <th>Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="cita" items="${citas}">
                            <tr>
                                <td>${cita.codigoCita}</td>
                                <td>${cita.nombreMascota}</td>
                                <td>${cita.nombreCliente}</td>
                                <td>${cita.fechaCita}</td>
                                <td>${cita.horaInicio}</td>
                                <td>${cita.horaFin}</td>
                                <td>${cita.estado}</td>
                                <td>
                                    <c:choose>
                                        <%-- CITAS PENDIENTES --%>
                                        <c:when test="${cita.estado eq 'Pendiente'}">
                                            <div class="d-flex gap-2">
                                                <%-- CONFIRMAR --%>
                                                <form action="${pageContext.request.contextPath}/agenda-veterinario"
                                                      method="post">
                                                    <input type="hidden" name="idCita"
                                                           value="${cita.idCita}">
                                                    <input type="hidden" name="accion"
                                                           value="confirmar">
                                                    <button type="submit" class="btn btn-success btn-sm">
                                                        Confirmar
                                                    </button>
                                                </form>
                                                <%-- RECHAZAR --%>
                                                <form action="${pageContext.request.contextPath}/agenda-veterinario"
                                                      method="post"
                                                      onsubmit="return confirm('¿Está seguro de rechazar esta cita?');">
                                                    <input type="hidden" name="idCita"
                                                           value="${cita.idCita}">
                                                    <input type="hidden" name="accion"
                                                           value="rechazar">
                                                    <button type="submit" class="btn btn-danger btn-sm">
                                                        Rechazar
                                                    </button>
                                                </form>
                                            </div>
                                        </c:when>
                                        <%-- CITAS CONFIRMADAS --%>
                                        <c:when test="${cita.estado eq 'Confirmada'}">
                                            <form action="${pageContext.request.contextPath}/agenda-veterinario"
                                                  method="post">
                                                <input type="hidden" name="idCita"
                                                       value="${cita.idCita}">
                                                <input type="hidden" name="accion"
                                                       value="iniciarAtencion">
                                                <button type="submit" class="btn btn-primary btn-sm">
                                                    Iniciar atención
                                                </button>
                                            </form>
                                        </c:when>
                                        <%-- CITAS EN PROCESO --%>
                                        <c:when test="${cita.estado eq 'En proceso'}">
                                            <a href="${pageContext.request.contextPath}/registrar-nota-veterinaria?idCita=${cita.idCita}"
                                               class="btn btn-primary btn-sm">
                                                Registrar nota
                                            </a>
                                        </c:when>
                                        <%-- CITAS FINALIZADAS --%>
                                        <c:when test="${cita.estado eq 'Finalizada'}">
                                            <a href="${pageContext.request.contextPath}/registrar-nota-veterinaria?accion=ver&idCita=${cita.idCita}"
                                               class="btn btn-info btn-sm">
                                                Ver nota
                                            </a>
                                        </c:when>
                                        <%-- CITAS FINALIZADAS, RECHAZADAS O CANCELADAS --%>
                                        <c:otherwise>
                                            <span class="text-muted">Sin acciones disponibles</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>