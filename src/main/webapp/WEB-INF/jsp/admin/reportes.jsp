<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>

<div class="container mt-4">
    <h2 class="mb-4">Reportes</h2>
    <p class="text-muted">
        Consulte los servicios más solicitados por los clientes.
    </p>
    <div class="card shadow-sm">
        <div class="card-body">
            <h5 class="mb-3">Servicios más solicitados</h5>
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Servicio</th>
                            <th>Cantidad solicitada</th>
                            <th>Cantidad de citas</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="servicio" items="${servicios}">
                            <tr>
                                <td>
                                    <c:out value="${servicio.idServicio}"/>
                                </td>
                                <td>
                                    <c:out value="${servicio.servicio}"/>
                                </td>
                                <td>
                                    <c:out value="${servicio.cantidadSolicitada}"/>
                                </td>
                                <td>
                                    <c:out value="${servicio.cantidadCitas}"/>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty servicios}">
                            <tr>
                                <td colspan="4" class="text-center text-muted">
                                    Todavia no hay servicios solicitados para mostrar.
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
