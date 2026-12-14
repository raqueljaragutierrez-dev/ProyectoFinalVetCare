<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core"%>

<jsp:include page="/WEB-INF/jsp/comun/encabezado.jsp"/>

<div class="container mt-4 mb-5">
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div>
            <h2>Mis notificaciones</h2>
            <p class="text-muted">
                Consulta las notificaciones relacionadas con tu cuenta.
            </p>
        </div>
        <c:if test="${cantidadNoLeidas > 0}">
            <span class="badge bg-primary">
                ${cantidadNoLeidas} sin leer
            </span>
        </c:if>
    </div>
    <c:if test="${cantidadNoLeidas > 0}">
        <form action="${pageContext.request.contextPath}/notificaciones"
              method="post" class="mb-3">
            <input type="hidden" name="accion" value="marcarTodas">
            <button type="submit" class="btn btn-outline-primary">
                Marcar todas como leídas
            </button>
        </form>
    </c:if>
    <c:choose>
        <c:when test="${empty notificaciones}">
            <div class="alert alert-info">
                No tienes notificaciones por el momento.
            </div>
        </c:when>
        <c:otherwise>
            <div class="list-group">
                <c:forEach var="notificacion" items="${notificaciones}">
                    <div class="list-group-item mb-2
                         ${notificacion.leida ? '' : 'border-primary'}">
                        <div class="d-flex justify-content-between">
                            <h5 class="mb-1">
                                <c:out value="${notificacion.titulo}"/>
                            </h5>
                            <c:choose>
                                <c:when test="${notificacion.leida}">
                                    <span class="badge bg-secondary">
                                        Leída
                                    </span>
                                </c:when>
                                <c:otherwise>
                                    <span class="badge bg-primary">
                                        Nueva
                                    </span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <p class="mb-2">
                            <c:out value="${notificacion.mensaje}"/>
                        </p>
                        <small class="text-muted">
                            ${notificacion.fechaCreacion}
                        </small>
                        <c:if test="${notificacion.leida == false}">
                            <form action="${pageContext.request.contextPath}/notificaciones"
                                  method="post" class="mt-2">
                                <input type="hidden" name="accion"
                                       value="marcar">
                                <input type="hidden" name="idNotificacion"
                                       value="${notificacion.idNotificacion}">
                                <button type="submit"
                                        class="btn btn-sm btn-outline-primary">
                                    Marcar como leída
                                </button>
                            </form>
                        </c:if>
                    </div>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</div>

<jsp:include page="/WEB-INF/jsp/comun/pie.jsp"/>
