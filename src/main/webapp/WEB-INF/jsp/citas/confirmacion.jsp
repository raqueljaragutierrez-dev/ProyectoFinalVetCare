
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-5 mb-5">
    <div class="card shadow-sm">
        <div class="card-body text-center p-4">
            <h2 class="text-success mb-3">
                ¡Cita registrada correctamente!
            </h2>
            <p>
                Su solicitud de cita ha sido registrada en VetCare.
            </p>
            <hr>
            <h5>Detalles de la cita</h5>
            <p>
                <strong>Código de cita:</strong>
                <c:out value="${cita.codigoCita}"/>
            </p>
            <p>
                <strong>Fecha:</strong>
                <c:out value="${param.fecha}"/>
            </p>
            <p>
                <strong>Hora de inicio:</strong>
                <c:out value="${param.horaInicio}"/>
            </p>
            <p>
                <strong>Hora de finalización:</strong>
                <c:out value="${cita.horaFin}"/>
            </p>
            <p>
                <strong>Total:</strong>
                ₡<c:out value="${cita.total}"/>
            </p>
            <p>
                <strong>Estado:</strong>
                <c:out value="${cita.estado}"/>
            </p>
            <hr>
            <a href="${pageContext.request.contextPath}/index.jsp"
               class="btn btn-primary">
                Volver al inicio
            </a>
        </div>
    </div>
</div>
<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
