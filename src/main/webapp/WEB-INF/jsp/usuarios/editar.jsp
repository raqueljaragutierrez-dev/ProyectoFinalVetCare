
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <h2 class="mb-4">Modificar veterinario</h2>
    <p class="text-muted">
        Modifique los datos del veterinario seleccionado.
    </p>
    <!-- MOSTRAR MENSAJES DE ERROR -->
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <form action="${pageContext.request.contextPath}/admin/usuarios"
          method="post">
        <!-- IDENTIFICAR LA ACCION -->
        <input type="hidden" name="accion" value="actualizar">
        <input type="hidden" name="idUsuario"
               value="${veterinario.idUsuario}">
        <!-- NOMBRE COMPLETO -->
        <div class="mb-3">
            <label for="nombreCompleto" class="form-label">
                Nombre completo
            </label>
            <input type="text"
                   class="form-control"
                   id="nombreCompleto"
                   name="nombreCompleto"
                   value="<c:out value='${veterinario.nombreCompleto}'/>"
                   maxlength="150"
                   required>
        </div>
        <!-- IDENTIFICACION (NO SE PUEDE MODIFICAR) -->
        <div class="mb-3">
            <label for="identificacion" class="form-label">
                Identificación
            </label>
            <input type="text"
                   class="form-control"
                   id="identificacion"
                   value="<c:out value='${veterinario.identificacion}'/>"
                   readonly>
            <div class="form-text">
                La identificación no se puede modificar.
            </div>
        </div>
        <!-- CORREO -->
        <div class="mb-3">
            <label for="correo" class="form-label">
                Correo electrónico
            </label>
            <input type="email"
                   class="form-control"
                   id="correo"
                   name="correo"
                   value="<c:out value='${veterinario.correo}'/>"
                   maxlength="150"
                   required>
        </div>
        <!-- TELEFONO -->
        <div class="mb-3">
            <label for="telefono" class="form-label">
                Teléfono
            </label>
            <input type="tel"
                   class="form-control"
                   id="telefono"
                   name="telefono"
                   value="<c:out value='${veterinario.telefono}'/>"
                   maxlength="20"
                   required>
        </div>
        <!-- ESTADO -->
        <div class="mb-3">
            <label for="estado" class="form-label">
                Estado
            </label>
            <select class="form-select"
                    id="estado"
                    name="estado"
                    required>
                <option value="Activo"
                        ${veterinario.estado eq 'Activo' ? 'selected' : ''}>
                    Activo
                </option>
                <option value="Inactivo"
                        ${veterinario.estado eq 'Inactivo' ? 'selected' : ''}>
                    Inactivo
                </option>
            </select>
        </div>
        <!-- BOTONES -->
        <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary">
                Guardar cambios
            </button>
            <a href="${pageContext.request.contextPath}/admin/usuarios"
               class="btn btn-secondary">
                Cancelar
            </a>
        </div>
    </form>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>