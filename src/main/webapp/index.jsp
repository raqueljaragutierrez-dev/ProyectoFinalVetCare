<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ include file="/WEB-INF/jsp/comun/encabezado.jsp" %>

<%-- Mensaje de bienvenida --%>
<div class="text-center py-5">
    <h1>Bienvenido a VetCare</h1>
    <p class="text-muted"> Cuidado y bienestar para tus mascotas.</p>
    <p>
        Estamos aquí para cuidar la salud y el bienestar de tus compañeros.
    </p>
</div>

<%-- Opciones principales de VetCare --%>
<section class="py-4">
    <div class="text-center mb-4">
        <h2>¿Qué deseas hacer?</h2>
        <p class="text-muted">Selecciona una de las siguientes opciones.</p>
    </div>
    <div class="row g-4 justify-content-center">
        <%-- Botón Ver servicios --%>
        <div class="col-md-5 col-lg-4">
            <a href="${pageContext.request.contextPath}/servicios"
               class="btn btn-vetcare w-100 py-4">
               <i class="bi bi-heart-pulse" style="font-size: 35px;"></i>
                <h5 class="mt-2 mb-0">Ver servicios</h5>
            </a>
        </div>
        <%-- Botón Solicitar cita --%>
        <div class="col-md-5 col-lg-4">
            <a href="${pageContext.request.contextPath}/solicitar-cita"
               class="btn btn-vetcare w-100 py-4">
                <i class="bi bi-calendar-check" style="font-size: 35px;"></i>
                <h5 class="mt-2 mb-0">Solicitar una cita</h5>
            </a>
        </div>
        <%-- Botón Registrarse --%>
        <div class="col-md-5 col-lg-4">
            <a href="${pageContext.request.contextPath}/registro"
               class="btn btn-vetcare w-100 py-4">
                <i class="bi bi-person-plus" style="font-size: 35px;"></i>
                <h5 class="mt-2 mb-0">Registrarse</h5>
            </a>
        </div>
        <%-- Botón Iniciar sesión --%>
        <div class="col-md-5 col-lg-4">
            <a href="${pageContext.request.contextPath}/login"
               class="btn btn-vetcare w-100 py-4">
                <i class="bi bi-box-arrow-in-right" style="font-size: 35px;"></i>
                <h5 class="mt-2 mb-0">Iniciar sesión</h5>
            </a>
        </div>
    </div>

</section>

<%@ include file="/WEB-INF/jsp/comun/pie.jsp" %>