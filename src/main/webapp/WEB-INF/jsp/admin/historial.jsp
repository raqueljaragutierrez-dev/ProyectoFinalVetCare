
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4">
    <h2 class="mb-4">Historial de acciones</h2>
    <p class="text-muted">
        Consulte las acciones realizadas por los usuarios del sistema.
    </p>
    <div class="card shadow-sm">
        <div class="card-body">
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Usuario</th>
                            <th>Tipo de acción</th>
                            <th>Descripción</th>
                            <th>Fecha y hora</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="accion" items="${historial}">
                            <tr>
                                <td>
                                    <c:out value="${accion.idHistorial}"/>
                                </td>
                                <td>
                                    <c:out value="${accion.nombreUsuario}"/>
                                </td>
                                <td>
                                    <c:out value="${accion.tipoAccion}"/>
                                </td>
                                <td>
                                    <c:out value="${accion.descripcion}"/>
                                </td>
                                <td>
                                    <c:out value="${accion.fechaAccion}"/>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty historial}">
                            <tr>
                                <td colspan="5" class="text-center text-muted">
                                    Todavía no hay acciones registradas.
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>