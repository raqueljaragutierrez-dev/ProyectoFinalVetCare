<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp" />
<div class="container mt-4">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Administración de servicios</h2>
        <a href="${pageContext.request.contextPath}/admin/servicios?accion=nuevo"
           class="btn btn-primary">
            Nuevo servicio
        </a>
    </div>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <div class="card shadow-sm">
        <div class="card-body">
            <h5 class="card-title mb-3">Servicios registrados</h5>
            <div class="table-responsive">
                <table class="table table-striped table-hover align-middle">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Descripcion</th>
                            <th>Precio</th>
                            <th>Duracion</th>
                            <th>Estado</th>
                            <th class="text-end">Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="servicio" items="${servicios}">
                            <tr>
                                <td>
                                    <c:out value="${servicio.idServicio}"/>
                                </td>
                                <td>
                                    <c:out value="${servicio.nombre}"/>
                                </td>
                                <td>
                                    <c:out value="${servicio.descripcion}"/>
                                </td>
                                <td>
                                    ₡<c:out value="${servicio.precio}"/>
                                </td>
                                <td>
                                    <c:out value="${servicio.duracionMinutos}"/> min
                                </td>
                                <td>
                                    <c:choose>
                                        <c:when test="${servicio.estado eq 'Activo'}">
                                            <span class="badge bg-success">Activo</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary">Inactivo</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <td class="text-end">
                                    <a href="${pageContext.request.contextPath}/admin/servicios?accion=editar&id=${servicio.idServicio}"
                                       class="btn btn-sm btn-outline-secondary">
                                        Editar
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                        <c:if test="${empty servicios}">
                            <tr>
                                <td colspan="7" class="text-center text-muted">
                                    No hay servicios registrados.
                                </td>
                            </tr>
                        </c:if>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp" />
