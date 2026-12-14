
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp" />
<div class="container mt-4">
    <h2 class="mb-4">
        <c:choose>
            <c:when test="${not empty categoria}">
                Editar categoría
            </c:when>
            <c:otherwise>
                Registrar categoría
            </c:otherwise>
        </c:choose>
    </h2>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <div class="card shadow-sm">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/categorias"
                  method="POST">
                <input type="hidden"
                       name="idCategoria"
                       value="<c:out value='${categoria.idCategoria}'/>">
                <div class="mb-3">
                    <label for="nombre" class="form-label">Nombre de la categoria</label>
                    <input type="text"
                           class="form-control"
                           id="nombre"
                           name="nombre"
                           maxlength="80"
                           value="<c:out value='${categoria.nombre}'/>"
                           required>
                </div>
                <div class="mb-3">
                    <label for="descripcion" class="form-label">Descripcion</label>
                    <textarea class="form-control"
                              id="descripcion"
                              name="descripcion"
                              rows="3"
                              maxlength="255"><c:out value="${categoria.descripcion}"/></textarea>
                </div>
                <button type="submit" class="btn btn-primary">
                    <c:choose>
                        <c:when test="${not empty categoria}">Actualizar categoria</c:when>
                        <c:otherwise>Guardar categoria </c:otherwise>
                    </c:choose>
                </button>
                <a href="${pageContext.request.contextPath}/categorias"
                   class="btn btn-secondary">
                    Cancelar
                </a>
            </form>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/comun/pie.jsp" />