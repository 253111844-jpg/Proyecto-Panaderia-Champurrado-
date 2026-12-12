<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Reportes"/>
<%@ include file="_cabecera.jspf" %>
<c:set var="rango" value="desde=${periodo.desde()}&amp;hasta=${periodo.hasta()}"/>
<section class="seccion">
  <span class="etiqueta">Reportes</span>
  <h2>Corte y reportes</h2>
  <%@ include file="_mensajes.jspf" %>
  <nav class="pestanas">
    <a class="${tipo eq 'corte' ? 'activa' : ''}" href="${base}/reportes?tipo=corte&amp;${rango}">Corte de ventas</a>
    <a class="${tipo eq 'masvendidos' ? 'activa' : ''}" href="${base}/reportes?tipo=masvendidos&amp;${rango}">Más vendidos</a>
    <a class="${tipo eq 'stockbajo' ? 'activa' : ''}" href="${base}/reportes?tipo=stockbajo&amp;${rango}">Stock bajo</a>
    <a class="${tipo eq 'proveedores' ? 'activa' : ''}" href="${base}/reportes?tipo=proveedores&amp;${rango}">Compras por proveedor</a>
    <a class="${tipo eq 'inventario' ? 'activa' : ''}" href="${base}/reportes?tipo=inventario&amp;${rango}">Inventario valorizado</a>
  </nav>

  <form method="get" action="${base}/reportes" class="fila-form">
    <input type="hidden" name="tipo" value="${tipo}">
    <label class="campo"><span>Desde</span><input type="date" name="desde" value="${periodo.desde()}"></label>
    <label class="campo"><span>Hasta</span><input type="date" name="hasta" value="${periodo.hasta()}"></label>
    <button class="boton" type="submit">Ver</button>
    <button class="boton" type="submit" name="formato" value="csv">Descargar CSV</button>
    <c:if test="${tipo eq 'corte'}">
      <button class="boton" type="submit" name="formato" value="xlsx">Excel de las ventas</button>
    </c:if>
  </form>
  <c:if test="${tipo eq 'stockbajo' or tipo eq 'inventario'}">
    <p class="ayuda">Este reporte muestra la existencia actual; no usa el periodo.</p>
  </c:if>

  <table>
    <c:choose>
      <c:when test="${tipo eq 'masvendidos'}">
        <thead><tr><th>#</th><th>Código</th><th>Producto</th><th class="der">Piezas</th><th class="der">Importe</th></tr></thead>
        <tbody><c:forEach var="r" items="${filas}" varStatus="s"><tr><td>${s.count}</td>
          <td><c:out value="${r.codigo()}"/></td><td><c:out value="${r.nombre()}"/></td><td class="der">${r.piezas()}</td>
          <td class="der"><fmt:formatNumber value="${r.importe()}" pattern="$#,##0.00"/></td></tr></c:forEach></tbody>
      </c:when>
      <c:when test="${tipo eq 'stockbajo'}">
        <thead><tr><th>Código</th><th>Producto</th><th class="der">Existencia</th><th class="der">Mínimo</th></tr></thead>
        <tbody><c:forEach var="r" items="${filas}"><tr><td><c:out value="${r.codigo()}"/></td>
          <td><c:out value="${r.nombre()}"/></td><td class="der alerta">${r.stock()}</td><td class="der">${r.minimo()}</td></tr></c:forEach></tbody>
      </c:when>
      <c:when test="${tipo eq 'proveedores'}">
        <thead><tr><th>Proveedor</th><th class="der">Compras</th><th class="der">Total comprado</th></tr></thead>
        <tbody><c:forEach var="r" items="${filas}"><tr><td><c:out value="${r.proveedor()}"/></td>
          <td class="der">${r.numCompras()}</td><td class="der"><fmt:formatNumber value="${r.total()}" pattern="$#,##0.00"/></td></tr></c:forEach></tbody>
      </c:when>
      <c:when test="${tipo eq 'inventario'}">
        <thead><tr><th>Código</th><th>Producto</th><th class="der">Existencia</th><th class="der">Costo</th><th class="der">Valor a costo</th></tr></thead>
        <tbody><c:forEach var="r" items="${filas}"><tr><td><c:out value="${r.codigo()}"/></td>
          <td><c:out value="${r.nombre()}"/></td><td class="der">${r.stock()}</td>
          <td class="der"><fmt:formatNumber value="${r.costo()}" pattern="$#,##0.00"/></td>
          <td class="der"><fmt:formatNumber value="${r.valor()}" pattern="$#,##0.00"/></td></tr></c:forEach></tbody>
      </c:when>
      <c:otherwise>
        <thead><tr><th>Fecha</th><th>Usuario</th><th class="der">Ventas</th><th class="der">Piezas</th><th class="der">Dinero</th></tr></thead>
        <tbody>
        <c:forEach var="r" items="${filas}"><tr><td><c:out value="${r.fechaTexto()}"/></td>
          <td><c:out value="${r.usuario()}"/></td><td class="der">${r.numVentas()}</td><td class="der">${r.piezas()}</td>
          <td class="der"><fmt:formatNumber value="${r.total()}" pattern="$#,##0.00"/></td></tr></c:forEach>
        <c:if test="${not empty filas}">
          <tr class="fila-total"><td colspan="2">Total del periodo</td><td class="der">${totalCorte.numVentas()}</td>
            <td class="der">${totalCorte.piezas()}</td>
            <td class="der"><fmt:formatNumber value="${totalCorte.total()}" pattern="$#,##0.00"/></td></tr>
        </c:if>
        </tbody>
      </c:otherwise>
    </c:choose>
    <c:if test="${empty filas}"><tbody><tr><td colspan="5">Sin datos para este reporte.</td></tr></tbody></c:if>
  </table>
</section>
<%@ include file="_pie.jspf" %>
