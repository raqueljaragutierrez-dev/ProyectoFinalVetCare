<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp" />
<div class="container mt-4">
    <%-- Encabezado de la administracion de categorias --%>
    <div class="d-flex justify-content-between align-items-center mb-4">
        <h2>Administracion de categorías</h2>
        <%-- El administrador puede registrar nuevas categorias --%>
        <c:if test="${sessionScope.usuario.idRol == 1}">
            <a href="${pageContext.request.contextPath}/categorias?accion=nuevo"
               class="btn btn-primary"> Nueva categoria
            </a>
        </c:if>
    </div>
    <%-- Mensaje de error --%>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <div class="card shadow-sm">
        <div class="card-body">
            <h5 class="card-title mb-3">Categorías registradas</h5>
            <div class="table-responsive">
                <table class="table table-striped table-hover">
                    <thead class="table-dark">
                        <tr>
                            <th>ID</th>
                            <th>Nombre</th>
                            <th>Descripción</th>
                            <th>Estado</th>
                            <th class="text-end">Acciones</th>
                        </tr>
                    </thead>
                    <tbody>
                        <%-- Recorre todas las categorias enviadas por el Servlet --%>
                        <c:forEach var="categoria" items="${categorias}">
                            <tr>
                                <td> <c:out value="${categoria.idCategoria}"/></td>
                                <td> <c:out value="${categoria.nombre}"/></td>
                                <td> <c:out value="${categoria.descripcion}"/></td>
                                <%-- Muestra el estado de la categoría --%>
                                <td>
                                    <c:choose>
                                        <c:when test="${categoria.estado eq 'Activo'}">
                                            <span class="badge bg-success">Activo</span>
                                        </c:when>
                                        <c:otherwise>
                                            <span class="badge bg-secondary">Inactivo</span>
                                        </c:otherwise>
                                    </c:choose>
                                </td>
                                <%-- Acciones disponibles para el administrador --%>
                                <td class="text-end">
                                    <c:if test="${sessionScope.usuario.idRol == 1}">
                                        <%-- Editar categoría --%>
                                        <a href="${pageContext.request.contextPath}/categorias?accion=editar&id=${categoria.idCategoria}"
                                           class="btn btn-sm btn-outline-secondary">
                                            Editar
                                        </a>
                                        <%-- Desactivar categoría --%>
                                        <c:if test="${categoria.estado eq 'Activo'}">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/categorias"
                                                  class="d-inline"
                                                  onsubmit="return confirm('¿Desactivar esta categoría?')">
                                                <input type="hidden"
                                                       name="accion"
                                                       value="desactivar">
                                                <input type="hidden"
                                                       name="idCategoria"
                                                       value="<c:out value='${categoria.idCategoria}'/>">
                                                <button type="submit"class="btn btn-sm btn-outline-danger">
                                                    Desactivar
                                                </button>
                                            </form>
                                        </c:if>
                                        <%-- Activar categoria --%>
                                        <c:if test="${categoria.estado eq 'Inactivo'}">
                                            <form method="post"
                                                  action="${pageContext.request.contextPath}/categorias"
                                                  class="d-inline"
                                                  onsubmit="return confirm('¿Activar esta categoría?')">
                                                <input type="hidden"
                                                       name="accion"
                                                       value="activar">
                                                <input type="hidden"
                                                       name="idCategoria"
                                                       value="<c:out value='${categoria.idCategoria}'/>">
                                                <button type="submit"class="btn btn-sm btn-outline-success">
                                                    Activar
                                                </button>
                                            </form>
                                        </c:if>
                                    </c:if>
                                </td>
                            </tr>
                        </c:forEach>
                        <%-- Mensaje cuando no existen categorias --%>
                        <c:if test="${empty categorias}">
                            <tr>
                                <td colspan="5" class="text-center text-muted">
                                    No hay categorías registradas.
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