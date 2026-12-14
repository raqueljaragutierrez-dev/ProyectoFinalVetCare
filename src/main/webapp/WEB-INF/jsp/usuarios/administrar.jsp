<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <h2 class="mb-4">Administración de usuarios</h2>
    <c:if test="${param.registro eq 'exitoso'}">
        <div class="alert alert-success" role="alert">
            El veterinario se registró correctamente.
        </div>
    </c:if>
    <c:if test="${param.actualizacion eq 'exitosa'}">
        <div class="alert alert-success" role="alert">
            Los datos del veterinario se actualizaron correctamente.
        </div>
    </c:if>
    <p class="text-muted">
        Consulte los clientes, veterinarios y administradores registrados
        en VetCare.
    </p>
    <div class="mb-3">
        <a href="${pageContext.request.contextPath}/admin/usuarios?accion=nuevo"
           class="btn btn-primary">
            Registrar veterinario
        </a>
    </div>
    <div class="table-responsive">
        <table class="table table-bordered table-striped align-middle">
            <thead class="table-dark">
                <tr>
                    <th>ID</th>
                    <th>Nombre completo</th>
                    <th>Identificación</th>
                    <th>Correo</th>
                    <th>Teléfono</th>
                    <th>Rol</th>
                    <th>Estado</th>
                    <th>Acciones</th>
                </tr>
            </thead>
            <tbody>
                <c:forEach var="usuario" items="${usuarios}">
                    <tr>
                        <td><c:out value="${usuario.idUsuario}"/></td>

                        <td><c:out value="${usuario.nombreCompleto}"/></td>

                        <td><c:out value="${usuario.identificacion}"/></td>

                        <td><c:out value="${usuario.correo}"/></td>

                        <td><c:out value="${usuario.telefono}"/></td>
                        <td>
                            <c:choose>
                                <c:when test="${usuario.idRol == 1}">
                                    Administrador
                                </c:when>
                                <c:when test="${usuario.idRol == 2}">
                                    Veterinario
                                </c:when>
                                <c:when test="${usuario.idRol == 3}">
                                    Cliente
                                </c:when>
                            </c:choose>
                        </td>
                        <td>
                            <c:choose>
                                <c:when test="${usuario.estado eq 'Activo'}">
                                    <span class="badge bg-success">Activo</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-secondary">Inactivo</span>
                                </c:otherwise>
                            </c:choose>
                        </td>
                        <td>
                            <%-- MODIFICAR DATOS DEL VETERINARIO --%>
                            <c:if test="${usuario.idRol == 2}">
                                <a href="${pageContext.request.contextPath}/admin/usuarios?accion=editar&idUsuario=${usuario.idUsuario}"
                                   class="btn btn-warning btn-sm mb-1">
                                    Modificar
                                </a>
                            </c:if>
                            <%-- ACTIVAR O DESACTIVAR VETERINARIOS Y CLIENTES --%>
                            <c:if test="${usuario.idRol == 2 || usuario.idRol == 3}">
                                <form action="${pageContext.request.contextPath}/admin/usuarios"
                                      method="post" class="d-inline">
                                    <input type="hidden" name="accion" value="cambiarEstado">
                                    <input type="hidden" name="idUsuario" value="${usuario.idUsuario}">
                                    <c:choose>
                                        <c:when test="${usuario.estado eq 'Activo'}">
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
                            </c:if>
                        </td>
                    </tr>
                </c:forEach>
                <c:if test="${empty usuarios}">
                    <tr>
                        <td colspan="8" class="text-center">
                            No hay usuarios registrados.
                        </td>
                    </tr>
                </c:if>
            </tbody>
        </table>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>