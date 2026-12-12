<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Ventas"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Historial</span>
  <h2>Ventas</h2>
  <%@ include file="_mensajes.jspf" %>
  <form method="get" action="${base}/historial" class="fila-form">
    <label class="campo"><span>Desde</span><input type="date" name="desde" value="${periodo.desde()}"></label>
    <label class="campo"><span>Hasta</span><input type="date" name="hasta" value="${periodo.hasta()}"></label>
    <button class="boton" type="submit">Ver</button>
  </form>
  <table>
    <thead><tr><th>Folio</th><th>Fecha y hora</th><th>Atendió</th><th class="der">Piezas</th>
      <th class="der">Total</th><th>Estado</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="v" items="${lista}">
      <tr class="${v.cancelada() ? 'inactivo' : ''}">
        <td><c:out value="${v.folio()}"/></td>
        <td><c:out value="${v.fechaHoraTexto()}"/></td>
        <td><c:out value="${v.cajero()}"/></td>
        <td class="der">${v.piezas()}</td>
        <td class="der"><fmt:formatNumber value="${v.total()}" pattern="$#,##0.00"/></td>
        <td><c:out value="${v.estado()}"/></td>
        <td>
          <a class="enlace" href="${base}/recibo?id=${v.id()}">Recibo</a>
          <c:if test="${not v.cancelada()}">
            <form method="post" action="${base}/historial" class="en-linea"
                  onsubmit="return confirm('¿Cancelar la venta ${v.folio()}? Sus productos regresan a la existencia.');">
              <input type="hidden" name="accion" value="cancelar">
              <input type="hidden" name="id" value="${v.id()}">
              <input type="hidden" name="desde" value="${periodo.desde()}">
              <input type="hidden" name="hasta" value="${periodo.hasta()}">
              <button class="enlace peligro" type="submit">Cancelar</button>
            </form>
          </c:if>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty lista}"><tr><td colspan="7">No hay ventas en el periodo.</td></tr></c:if>
    </tbody>
  </table>
</section>
<%@ include file="_pie.jspf" %>
