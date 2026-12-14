
<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4">
    <h2 class="mb-4">Registrar disponibilidad</h2>
    <form action="${pageContext.request.contextPath}/admin/disponibilidad"
          method="POST">
        <input type="hidden" name="accion" value="registrar">
        <div class="mb-3">
            <label class="form-label">Veterinario</label>
            <select name="idVeterinario" class="form-select" required>
                <option value="">Seleccione un veterinario</option>

                <c:forEach var="veterinario" items="${veterinarios}">
                    <option value="${veterinario.idUsuario}">
                        <c:out value="${veterinario.nombreCompleto}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="mb-3">
            <label class="form-label">Día de la semana</label>
            <select name="diaSemana" class="form-select" required>
                <option value="">Seleccione un día</option>
                <option value="Lunes">Lunes</option>
                <option value="Martes">Martes</option>
                <option value="Miercoles">Miércoles</option>
                <option value="Jueves">Jueves</option>
                <option value="Viernes">Viernes</option>
                <option value="Sabado">Sábado</option>
                <option value="Domingo">Domingo</option>
            </select>
        </div>
        <div class="mb-3">
            <label class="form-label">Hora de inicio</label>
            <input type="time" name="horaInicio"
                   class="form-control" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Hora de finalización</label>
            <input type="time" name="horaFin"
                   class="form-control" required>
        </div>
        <button type="submit" class="btn btn-primary">
            Registrar horario
        </button>
        <a href="${pageContext.request.contextPath}/admin/disponibilidad"
           class="btn btn-secondary">
            Cancelar
        </a>
    </form>

</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
