<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Recibo ${venta.folio()}"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">${venta.cancelada() ? 'Venta cancelada' : 'Recibo'}</span>
  <h2><c:out value="${venta.folio()}"/></h2>
  <pre class="recibo"><c:out value="${texto}"/></pre>
  <p class="acciones no-imprimir">
    <button class="boton principal" type="button" onclick="window.print()">Imprimir</button>
    <a class="boton" href="${base}/recibo?id=${venta.id()}&amp;descargar=1">Descargar .txt</a>
    <a class="boton" href="${base}/ventas">Volver a cobrar</a>
    <c:if test="${rol eq 'ADMIN'}"><a class="boton" href="${base}/historial">Ventas del día</a></c:if>
  </p>
</section>
<%@ include file="_pie.jspf" %>
