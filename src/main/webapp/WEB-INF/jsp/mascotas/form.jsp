
<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>

<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>
<div class="row justify-content-center">
    <div class="col-md-8 col-lg-7">
        <div class="card shadow-sm">
            <div class="card-body p-4">
                <h2>${param.accion =='resgistrar 'or empty mascota ? 'Registrar mascota' : 'Editar mascota'}</h2>
                <p class="text-muted">
                    Complete los siguientes datos para registrar su mascota.
                </p>
                <c:if test="${not empty error}">
                    <div class="alert alert-danger">
                        <c:out value="${error}"/>
                    </div>
                </c:if>
                <form action="${pageContext.request.contextPath}/mis-mascotas"
                      method="POST">
                    <input type="hidden" name="accion"value="${param.accion == 'registrar'or empty mascota ? 'registrar' : 'actualizar'}">
                    <input type="hidden" name="idMascota"
                           value="${mascota.idMascota}">
                    <div class="mb-3">
                        <label for="nombre" class="form-label">
                            Nombre de la mascota
                        </label>
                        <input type="text" name="nombre" class="form-control"
                               value="${mascota.nombre}" maxlength="80" required>
                    </div>
                    <div class="mb-3">
                        <label for="especie" class="form-label">
                            Especie
                        </label>
                        <select class="form-select"
                                id="especie"
                                name="especie"
                                required>
                            <option value="">Seleccione una especie</option>
                            <option value="Perro" ${mascota.especie == 'Perro' ? 'selected' : ''}>Perro</option>
                            <option value="Gato" ${mascota.especie == 'Gato' ? 'selected' : ''}>Gato</option>
                            <option value="Ave" ${mascota.especie == 'Ave' ? 'selected' : ''}>Ave</option>
                            <option value="Conejo" ${mascota.especie == 'Conejo' ? 'selected' : ''}>Conejo</option>
                            <option value="Otro" ${mascota.especie == 'Otro' ? 'selected' : ''}>Otro</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="raza" class="form-label">
                            Raza
                        </label>
                        <input type="text" name="raza" class="form-control"
                               value="${mascota.raza}" maxlength="80" required>
                    </div>
                    <div class="mb-3">
                        <label for="fechaNacimiento" class="form-label">
                            Fecha de nacimiento
                        </label>
                        <input type="date"
                               class="form-control"
                               id="fechaNacimiento"
                               name="fechaNacimiento"
                               value="${mascota.fechaNacimiento}">
                    </div>
                    <div class="mb-3">
                        <label for="sexo" class="form-label">
                            Sexo
                        </label>
                        <select class="form-select"
                                id="sexo"
                                name="sexo">
                            <option value="">Seleccione una opción</option>
                            <option value="Macho" ${mascota.sexo == 'Macho' ? 'selected' : ''}>Macho</option>
                            <option value="Hembra" ${mascota.sexo == 'Hembra' ? 'selected' : ''}>Hembra</option>
                            <option value="No especificado" ${mascota.sexo == 'No especificado' ? 'selected' : ''}>No especificado</option>
                        </select>
                    </div>
                    <div class="mb-3">
                        <label for="peso" class="form-label">
                            Peso (kg)
                        </label>
                        <input type="number"
                               class="form-control"
                               id="peso"
                               name="peso"
                               min="0.01"
                               step="0.01"
                               placeholder="Ejemplo: 5.50"
                               value="${mascota.peso}">
                    </div>
                    <div class="mb-3">
                        <label for="observaciones" class="form-label">
                            Observaciones
                        </label>
                        <textarea class="form-control"
                                  id="observaciones"
                                  name="observaciones"
                                  rows="3"
                                  maxlength="300"><c:out value="${mascota.observaciones}"/></textarea>
                    </div>
                    <div class="d-flex gap-2">
                        <button type="submit" class="btn btn-primary">
                            ${param.accion == 'registrar'or empty mascota ? 'Guardar mascota' : 'Actualizar mascota'}
                        </button>
                        <a href="${pageContext.request.contextPath}/mis-mascotas"
                           class="btn btn-secondary">
                            Cancelar
                        </a>
                    </div>
                </form>
            </div>
        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>