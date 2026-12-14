
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>

<div class="container mt-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Administrar horarios de atencion veterinaria</h2>
        <a href="${pageContext.request.contextPath}/admin/disponibilidad?accion=nuevo"
           class="btn btn-primary">
            Registrar horario de atención
        </a>
    </div>
    <c:if test="${not empty sessionScope.mensajeDisponibilidad}">
        <div class="alert alert-info">
            <c:out value="${sessionScope.mensajeDisponibilidad}"/>
        </div>
        <c:remove var="mensajeDisponibilidad" scope="session"/>
    </c:if>
    <div class="table-responsive">
        <table class="table table-bordered table-striped align-middle">
            <thead class="table-dark">
                <tr>
                    <th>Veterinario</th>
                    <th>Día</th>
                    <th>Hora de inicio</th>
                    <th>Hora de finalización</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="horario" items="${horarios}">
                    <tr>
                        <td><c:out value="${horario.nombreVeterinario}"/></td>
                        <td><c:out value="${horario.diaSemana}"/></td>
                        <td><c:out value="${horario.horaInicio}"/></td>
                        <td><c:out value="${horario.horaFin}"/></td>
                        <td><c:out value="${horario.estado}"/></td>
                        <td>
                            <a href="${pageContext.request.contextPath}/admin/disponibilidad?accion=editar&id=${horario.idDisponibilidad}"
                               class="btn btn-warning btn-sm">
                                Modificar
                            </a>
                            <form action="${pageContext.request.contextPath}/admin/disponibilidad"
                                  method="POST" class="d-inline">
                                <input type="hidden" name="accion" value="cambiarEstado">
                                <input type="hidden" name="idDisponibilidad"
                                       value="${horario.idDisponibilidad}">
                                <c:choose>
                                    <c:when test="${horario.estado == 'Activo'}">
                                        <input type="hidden" name="estado" value="Inactivo">
                                        <button type="submit" class="btn btn-danger btn-sm">
                                            Desactivar
                                        </button>
                                    </c:when>
                                    <c:otherwise>
                                        <input type="hidden" name="estado" value="Activo">
                                        <button type="submit" class="btn btn-success btn-sm">
                                            Activar
                                        </button>
                                    </c:otherwise>
                                </c:choose>
                            </form>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty horarios}">
                    <tr>
                        <td colspan="6" class="text-center">
                            No hay horarios de disponibilidad registrados.
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>