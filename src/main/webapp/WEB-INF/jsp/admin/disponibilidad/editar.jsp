<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4">
    <h2 class="mb-4">Modificar disponibilidad</h2>
    <form action="${pageContext.request.contextPath}/admin/disponibilidad"
          method="POST">
        <input type="hidden" name="accion" value="actualizar">
        <input type="hidden" name="idDisponibilidad"
               value="${disponibilidad.idDisponibilidad}">
        <input type="hidden" name="idVeterinario"
               value="${disponibilidad.idVeterinario}">
        <div class="mb-3">
            <label class="form-label">Veterinario</label>
            <input type="text" class="form-control"
                   value="${disponibilidad.nombreVeterinario}"
                   readonly>
        </div>
        <div class="mb-3">
            <label class="form-label">Día de la semana</label>
            <select name="diaSemana" class="form-select" required>
                <option value="Lunes"
                        ${disponibilidad.diaSemana == 'Lunes' ? 'selected' : ''}>
                    Lunes
                </option>
                <option value="Martes"
                        ${disponibilidad.diaSemana == 'Martes' ? 'selected' : ''}>
                    Martes
                </option>
                <option value="Miercoles"
                        ${disponibilidad.diaSemana == 'Miercoles' ? 'selected' : ''}>
                    Miércoles
                </option>
                <option value="Jueves"
                        ${disponibilidad.diaSemana == 'Jueves' ? 'selected' : ''}>
                    Jueves
                </option>
                <option value="Viernes"
                        ${disponibilidad.diaSemana == 'Viernes' ? 'selected' : ''}>
                    Viernes
                </option>
                <option value="Sabado"
                        ${disponibilidad.diaSemana == 'Sabado' ? 'selected' : ''}>
                    Sábado
                </option>
                <option value="Domingo"
                        ${disponibilidad.diaSemana == 'Domingo' ? 'selected' : ''}>
                    Domingo
                </option>
            </select>
        </div>
        <div class="mb-3">
            <label class="form-label">Hora de inicio</label>
            <input type="time" name="horaInicio"
                   class="form-control"
                   value="${disponibilidad.horaInicio}" required>
        </div>
        <div class="mb-3">
            <label class="form-label">Hora de finalización</label>
            <input type="time" name="horaFin"
                   class="form-control"
                   value="${disponibilidad.horaFin}" required>
        </div>
        <button type="submit" class="btn btn-primary">
            Guardar cambios
        </button>
        <a href="${pageContext.request.contextPath}/admin/disponibilidad"
           class="btn btn-secondary">
            Cancelar
        </a>
    </form>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
