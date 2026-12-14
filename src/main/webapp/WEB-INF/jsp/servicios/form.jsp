<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp" />
<div class="container mt-4 mb-5">
    <h2 class="mb-4">
        <c:choose>
            <c:when test="${not empty servicio}">Editar servicio</c:when>
            <c:otherwise>Registrar nuevo servicio</c:otherwise>
        </c:choose>
    </h2>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <div class="card shadow-sm">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/admin/servicios"
                  method="POST">
                <input type="hidden"
                       name="idServicio"
                       value="${servicio.idServicio}">
                <div class="mb-3">
                    <label for="nombre" class="form-label">Nombre del servicio </label>
                    <input type="text"
                           class="form-control"
                           id="nombre"
                           name="nombre"
                           maxlength="100"
                           value="<c:out value='${servicio.nombre}'/>"
                           required>
                </div>
                <div class="mb-3">
                    <label for="descripcion" class="form-label"> Descripción</label>
                    <textarea class="form-control"
                              id="descripcion"
                              name="descripcion"
                              rows="3"
                              required><c:out value="${servicio.descripcion}"/></textarea>
                </div>
                <div class="mb-3">
                    <label for="idCategoria" class="form-label"> Categoría</label>
                    <select class="form-select"
                            id="idCategoria"
                            name="idCategoria"
                            required>
                        <option value="">Seleccione una categoría</option>
                        <c:forEach var="categoria" items="${categorias}">
                            <option value="${categoria.idCategoria}"
                                ${servicio.idCategoria == categoria.idCategoria ? 'selected' : ''}>
                                <c:out value="${categoria.nombre}"/>
                            </option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-3">
                    <label for="precio" class="form-label"> Precio (₡)</label>
                    <input type="number"
                           class="form-control"
                           id="precio"
                           name="precio"
                           min="0.01"
                           step="0.01"
                           value="<c:out value='${servicio.precio}'/>"
                           required>
                </div>
                <div class="mb-3">
                    <label for="duracionMinutos" class="form-label">Duración en minutos</label>
                    <input type="number"
                           class="form-control"
                           id="duracionMinutos"
                           name="duracionMinutos"
                           min="1"
                           step="1"
                           value="<c:out value='${servicio.duracionMinutos}'/>"
                           required>
                </div>
                <div class="mb-3">
                    <label for="imagen" class="form-label">Imagen del servicio</label>
                    <input type="text"
                           class="form-control"
                           id="imagen"
                           name="imagen"
                           maxlength="255"
                           value="<c:out value='${servicio.imagen}'/>"
                           placeholder="Ejemplo: bano-perros.jpg">
                    <div class="form-text">
                        Escriba el nombre del archivo de imagen.
                    </div>
                </div>
                <div class="d-flex gap-2">
                    <button type="submit" class="btn btn-primary">Guardar</button>
                    <a href="${pageContext.request.contextPath}/admin/servicios"
                       class="btn btn-secondary">
                        Cancelar
                    </a>
                </div>
            </form>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp" />