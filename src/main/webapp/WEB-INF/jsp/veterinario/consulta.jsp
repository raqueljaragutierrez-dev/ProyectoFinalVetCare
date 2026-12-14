
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>
<%@taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <h2 class="mb-4">Nota veterinaria</h2>
    <div class="card shadow-sm">
        <div class="card-header bg-dark text-white">
            Información de la consulta
        </div>
        <div class="card-body">
            <div class="mb-3">
                <label class="form-label fw-bold">
                    Motivo de consulta
                </label>
                <p class="form-control-plaintext">
                    <c:out value="${nota.motivoConsulta}"/>
                </p>
            </div>
            <div class="mb-3">
                <label class="form-label fw-bold">
                    Diagnóstico
                </label>
                <p class="form-control-plaintext">
                    <c:out value="${nota.diagnostico}"/>
                </p>
            </div>
            <div class="mb-3">
                <label class="form-label fw-bold">
                    Tratamiento
                </label>
                <p class="form-control-plaintext">
                    <c:out value="${nota.tratamiento}"/>
                </p>
            </div>
            <div class="mb-3">
                <label class="form-label fw-bold">
                    Observaciones
                </label>
                <p class="form-control-plaintext">
                    <c:out value="${nota.observaciones}"/>
                </p>
            </div>
            <div class="mb-3">
                <label class="form-label fw-bold">
                    Fecha de registro
                </label>
                <p class="form-control-plaintext">
                    <c:out value="${nota.fechaRegistro}"/>
                </p>
            </div>
            <a href="${pageContext.request.contextPath}/agenda-veterinario"
               class="btn btn-secondary">
                Volver a la agenda
            </a>
        </div>
    </div>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>