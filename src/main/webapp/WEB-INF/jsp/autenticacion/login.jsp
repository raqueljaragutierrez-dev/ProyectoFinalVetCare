<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>

<div class="container py-5">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4 p-md-5">
                    <div class="text-center mb-4">
                        <h2>Iniciar sesión</h2>
                        <p class="text-muted"> Ingresa tus datos para acceder a VetCare.</p>
                    </div>
                    <%-- Mensaje de error --%>
                    <% if (request.getAttribute("error") != null) { %>
                    <div class="alert alert-danger">
                        <c:out value="${requestScope.error}"/>
                    </div>
                    <% }%>
                    <form action="${pageContext.request.contextPath}/login"
                          method="POST">
                        <div class="mb-3">
                            <label for="correo" class="form-label"> Correo electrónico
                            </label>
                            <input type="email"
                                   class="form-control"
                                   id="correo"
                                   name="correo"
                                   value="<c:out value='${param.correo}'/>"
                                   maxlength="100"
                                   required>
                        </div>
                        <div class="mb-4">
                            <label for="contrasena" class="form-label"> Contraseña
                            </label>
                            <input type="password"
                                   class="form-control"
                                   id="contrasena"
                                   name="contrasena"
                                   required>
                        </div>
                        <button type="submit"
                                class="btn btn-vetcare w-100 py-2">Iniciar sesión
                        </button>
                    </form>
                    <div class="text-center mt-4">
                        <p class="mb-0">
                            ¿Todavía no tienes una cuenta?
                            <a href="${pageContext.request.contextPath}/registro">
                                Regístrate aquí
                            </a>
                        </p>
                    </div>

                </div>
            </div>

        </div>
    </div>
</div>

<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>
