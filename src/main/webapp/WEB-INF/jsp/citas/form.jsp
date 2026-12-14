<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>
<div class="container mt-4 mb-5">
    <c:choose>
        <c:when test="${modoEdicion}">
            <h2 class="mb-4">Modificar cita</h2>
        </c:when>
        <c:otherwise>
            <h2 class="mb-4">Solicitar una cita</h2>
        </c:otherwise>
    </c:choose>
    <c:if test="${not empty error}">
        <div class="alert alert-danger">
            <c:out value="${error}"/>
        </div>
    </c:if>
    <p>Complete los siguientes datos para solicitar una cita para su mascota.</p>
    <c:set var="accionFormulario"
           value="${modoEdicion ? 'modificar-cita' : 'solicitar-cita'}"/>
    <form action="${pageContext.request.contextPath}/${accionFormulario}"
          method="post">
        <c:if test="${modoEdicion}">
            <input type="hidden" name="idCita" value="${cita.idCita}">
        </c:if>
        <!-- SELECCIONAR MASCOTA -->
        <div class="mb-3">
            <label for="idMascota" class="form-label">
                Seleccione su mascota
            </label>
            <select class="form-select" id="idMascota"
                    name="idMascota" required>
                <option value="">Seleccione una mascota</option>
                <c:forEach var="mascota" items="${mascotas}">
                    <option value="${mascota.idMascota}"
                            <c:if test="${(modoEdicion and cita.idMascota == mascota.idMascota)
                                          or (not modoEdicion and idMascotaSeleccionada == mascota.idMascota)}">
                                  selected
                            </c:if>>   
                        ${mascota.nombre} - ${mascota.especie}
                    </option>
                </c:forEach>
            </select>
        </div>
        <!-- SELECCIONAR VETERINARIO -->
        <div class="mb-3">
            <label for="idVeterinario" class="form-label">
                Seleccione el veterinario
            </label>
            <select class="form-select" id="idVeterinario"
                    name="idVeterinario" required>
                <option value="">Seleccione un veterinario</option>
                <c:forEach var="veterinario" items="${veterinarios}">
                    <option value="${veterinario.idUsuario}"
                            <c:if test="${(modoEdicion and empty idVeterinarioSeleccionado
                                          and cita.idVeterinario == veterinario.idUsuario)
                                          or (not empty idVeterinarioSeleccionado
                                          and idVeterinarioSeleccionado == veterinario.idUsuario)}">
                                  selected
                            </c:if>>
                        ${veterinario.nombreCompleto}
                    </option>
                </c:forEach>
            </select>
        </div>
        <!-- SELECCIONAR SERVICIOS -->
        <div class="mb-3">
            <label class="form-label">
                Seleccione los servicios
            </label>
            <c:forEach var="servicio" items="${servicios}">
                <div class="form-check">
                    <input class="form-check-input" type="checkbox"
                           name="idServicios" value="${servicio.idServicio}"
                           id="servicio${servicio.idServicio}"
                           <c:if test="${(modoEdicion and empty serviciosSeleccionadosSet
                                         and serviciosCita.contains(servicio.idServicio))
                                         or serviciosSeleccionadosSet.contains(servicio.idServicio)}">
                                 checked
                           </c:if>>
                    <label class="form-check-label"
                           for="servicio${servicio.idServicio}">
                        ${servicio.nombre}
                        - ₡${servicio.precio}
                        (${servicio.duracionMinutos} minutos)
                    </label>
                </div>
            </c:forEach>
        </div>
        <!-- SELECCIONAR FECHA -->
        <div class="mb-3">
            <label for="fecha" class="form-label">
                Fecha de la cita
            </label>
            <input type="date"
                   class="form-control"
                   id="fecha"
                   name="fecha"
                   value="${modoEdicion and empty fechaSeleccionada ? cita.fechaCita : fechaSeleccionada}"
                   required>
        </div>
        <!-- BOTON PARA CONSULTAR HORARIOS -->
        <div class="mb-3">
            <button type="submit"
                    class="btn btn-info"
                    formaction="${pageContext.request.contextPath}/consultar-horarios">
                Consultar horarios disponibles
            </button>
        </div>
        <!-- SELECCIONAR HORA -->
        <div class="mb-3">
            <label for="horaInicio" class="form-label">
                Hora de inicio
            </label>
            <c:choose>
                <c:when test="${not empty horasDisponibles}">
                    <select class="form-select"
                            id="horaInicio"
                            name="horaInicio"
                            required>
                        <option value="">Seleccione una hora disponible</option>
                        <c:forEach var="hora" items="${horasDisponibles}">
                            <option value="${hora}"
                                    <c:if test="${(modoEdicion and empty param.horaInicio
                                                  and cita.horaInicio == hora)
                                                  or (not empty param.horaInicio
                                                  and param.horaInicio == hora)}">
                                          selected
                                    </c:if>>
                                ${hora}
                            </option>
                        </c:forEach>
                    </select>
                </c:when>
                <c:otherwise>
                    <c:choose>
                        <c:when test="${consultaRealizada and not empty idVeterinarioSeleccionado
                                        and not empty fechaSeleccionada
                                        and not empty serviciosSeleccionadosSet}">
                                <div class="alert alert-warning">
                                    <strong>Faltan datos para consultar los horarios.</strong>
                                    Verifique que haya seleccionado un veterinario,
                                    una fecha valida y al menos un servicio.
                                </div>
                        </c:when>
                        <c:otherwise>
                            <p class="text-muted">
                                Para consultar los horarios disponibles, seleccione
                                un veterinario, una fecha válida y al menos un servicio.
                                Si no se muestran horarios, verifique que los datos
                                seleccionados sean correctos o intente con otra fecha
                                o veterinario.
                            </p>
                        </c:otherwise>
                    </c:choose>
                </c:otherwise>
            </c:choose>
        </div>
        <button type="submit" class="btn btn-primary">
            <c:choose>
                <c:when test="${modoEdicion}">
                    Guardar cambios
                </c:when>
                <c:otherwise>
                    Solicitar cita
                </c:otherwise>
            </c:choose>
        </button>
        <a href="${pageContext.request.contextPath}/servicios"
           class="btn btn-secondary">
            Cancelar
        </a>
    </form>
</div>
<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
