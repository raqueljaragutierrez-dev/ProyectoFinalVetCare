
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <h2 class="mb-4">Nota veterinaria</h2>
    <p class="text-muted">
        Complete la información correspondiente a la atención de la mascota.
    </p>
    <!-- MOSTRAR MENSAJE DE ERROR -->
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            ${error}
        </div>
    </c:if>
    <!-- FORMULARIO DE NOTA VETERINARIA -->
    <div class="card shadow-sm">
        <div class="card-body">
            <form action="${pageContext.request.contextPath}/registrar-nota-veterinaria"
                  method="post">
                <input type="hidden" name="idCita" value="${idCita}">
                <!-- MOTIVO DE CONSULTA -->
                <div class="mb-3">
                    <label for="motivoConsulta" class="form-label">
                        Motivo de consulta
                    </label>
                    <textarea class="form-control"
                              id="motivoConsulta"
                              name="motivoConsulta"
                              rows="3"
                              required>${param.motivoConsulta}</textarea>
                </div>
                <!-- DIAGNOSTICO -->
                <div class="mb-3">
                    <label for="diagnostico" class="form-label">
                        Diagnóstico
                    </label>
                    <textarea class="form-control"
                              id="diagnostico"
                              name="diagnostico"
                              rows="3"
                              required>${param.diagnostico}</textarea>
                </div>
                <!-- TRATAMIENTO -->
                <div class="mb-3">
                    <label for="tratamiento" class="form-label">
                        Tratamiento
                    </label>
                    <textarea class="form-control"
                              id="tratamiento"
                              name="tratamiento"
                              rows="3"
                              required>${param.tratamiento}</textarea>
                </div>
                <!-- OBSERVACIONES -->
                <div class="mb-3">
                    <label for="observaciones" class="form-label">
                        Observaciones
                    </label>
                    <textarea class="form-control"
                              id="observaciones"
                              name="observaciones"
                              rows="3">${param.observaciones}</textarea>
                </div>
                <!-- BOTONES -->
                <div class="d-flex gap-2">
                    <button type="submit" class="btn btn-primary">
                        Guardar nota veterinaria
                    </button>
                    <a href="${pageContext.request.contextPath}/agenda-veterinario"
                       class="btn btn-secondary">
                        Regresar
                    </a>
                </div>
            </form>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
