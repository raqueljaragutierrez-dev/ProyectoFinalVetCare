<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-8 col-lg-6">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4 p-md-5">
                    <div class="text-center mb-4">
                        <h2>Crear una cuenta</h2>
                        <p class="text-muted">
                            Regístrate en VetCare y comienza a cuidar la salud de tus mascotas. </p>
                    </div>
                    <%-- Mensaje de error o resultado --%>
                    <% if (request.getAttribute("error") != null) { %>
                    <div class="alert alert-danger">
                        <c:out value="${requestScope.error}"/>
                    </div>
                    <% } %>

                    <% if (request.getAttribute("mensaje") != null) { %>
                    <div class="alert alert-success">
                        <c:out value="${requestScope.mensaje}"/>
                    </div>
                    <% }%>

                    <form action="${pageContext.request.contextPath}/registro"
                          method="POST">

                        <div class="mb-3">
                            <label for="nombreCompleto" class="form-label">Nombre completo </label>
                            <input type="text"
                                   class="form-control"
                                   id="nombreCompleto"
                                   name="nombreCompleto"
                                   maxlength="100"
                                   value="<c:out value='${param.nombreCompleto}'/>"
                                   required><%--indica q el campo es obligatorio--%>
                        </div>
                        <div class="mb-3">
                            <label for="identificacion" class="form-label">
                                Identificación
                            </label>
                            <input type="text"
                                   class="form-control"
                                   id="identificacion"
                                   name="identificacion"
                                   maxlength="30"
                                   value="<c:out value='${param.identificacion}'/>"
                                   required>
                        </div>

                        <div class="mb-3">
                            <label for="correo" class="form-label">
                                Correo electrónico
                            </label>
                            <input type="email"
                                   class="form-control"
                                   id="correo"
                                   name="correo"
                                   placeholder="ejemplo@email.com"
                                   maxlength="100"
                                   value="<c:out value='${param.correo}'/>"
                                   required>
                        </div>

                        <div class="mb-3">
                            <label for="telefono" class="form-label">
                                Teléfono
                            </label>
                            <input type="tel"
                                   class="form-control"
                                   id="telefono"
                                   name="telefono"
                                   maxlength="20"
                                   value="<c:out value='${param.telefono}'/>"
                                   required>
                        </div>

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
                            <small class="text-muted">
                                Debe tener al menos 8 caracteres,
                                incluyendo letras y números.
                            </small>
                        </div>
                        <div class="mb-4">
                            <label for="confirmarContrasena" class="form-label">
                                Confirmar contraseña <%--campo adicional para comprobar q ambas contraseñas coincidan--%>
                            </label>
                            <input type="password"
                                   class="form-control"
                                   id="confirmarContrasena"
                                   name="confirmarContrasena"
                                   minlength="8"
                                   required>
                        </div>
                        <button type="submit"
                                class="btn btn-vetcare w-100 py-2">
                            Crear cuenta
                        </button>
                    </form>
                    <div class="text-center mt-4">
                        <p class="mb-0">
                            ¿Ya tienes una cuenta?
                            <a href="${pageContext.request.contextPath}/login">
                                Inicia sesión
                            </a>
                        </p>
                    </div>

                </div>
            </div>

        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>
