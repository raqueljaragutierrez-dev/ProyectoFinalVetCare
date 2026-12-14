<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <h2 class="mb-4">Registrar veterinario</h2>
    <p class="text-muted">
        Complete todos los datos para crear la cuenta del veterinario.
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
        <input type="hidden" name="accion" value="registrar">
        <!-- NOMBRE COMPLETO -->
        <div class="mb-3">
            <label for="nombreCompleto" class="form-label">
                Nombre completo
            </label>
            <input type="text"
                   class="form-control"
                   id="nombreCompleto"
                   name="nombreCompleto"
                   maxlength="150"
                   required>
        </div>
        <!-- IDENTIFICACION -->
        <div class="mb-3">
            <label for="identificacion" class="form-label">
                Identificación
            </label>
            <input type="text"
                   class="form-control"
                   id="identificacion"
                   name="identificacion"
                   maxlength="30"
                   required>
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
                   placeholder="laura.perez@vetcare.com"
                   maxlength="150"
                   required>
            <div class="form-text">
                Utilice un correo con dominio @vetcare.com.
            </div>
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
                   maxlength="20"
                   required>
        </div>
        <!-- CONTRASEÑA -->
        <div class="mb-3">
            <label for="contrasena" class="form-label">
                Contraseña
            </label>
            <input type="password"
                   class="form-control"
                   id="contrasena"
                   name="contrasena"
                   minlength="8"
                   required>
            <div class="form-text">
                La contraseña debe tener al menos 8 caracteres.
            </div>
        </div>
        <!-- BOTONES -->
        <div class="d-flex gap-2">
            <button type="submit" class="btn btn-primary">
                Registrar veterinario
            </button>
            <a href="${pageContext.request.contextPath}/admin/usuarios"
               class="btn btn-secondary">
                Cancelar
            </a>
        </div>
    </form>
</div>
<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>