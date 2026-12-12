<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Menú"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta"><c:out value="${usuario.rol()}"/></span>
  <h2>Hola, <c:out value="${usuario.nombreCompleto()}"/></h2>
  <div class="accesos">
    <c:if test="${rol eq 'ADMIN' or rol eq 'CAJERO'}">
      <a class="boton principal" href="${base}/ventas">Cobrar en mostrador</a>
    </c:if>
    <c:if test="${rol eq 'ADMIN' or rol eq 'PANADERO'}">
      <a class="boton" href="${base}/inventario">Registrar producción o merma</a>
    </c:if>
    <c:if test="${rol eq 'ADMIN'}">
      <a class="boton" href="${base}/historial">Ventas del día</a>
      <a class="boton" href="${base}/reportes">Corte y reportes</a>
      <a class="boton" href="${base}/compras">Compras</a>
      <a class="boton" href="${base}/productos">Productos</a>
      <a class="boton" href="${base}/usuarios">Usuarios</a>
    </c:if>
  </div>
</section>
<%@ include file="_pie.jspf" %>
