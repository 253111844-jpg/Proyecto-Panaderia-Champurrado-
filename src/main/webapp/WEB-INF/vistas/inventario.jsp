<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Inventario"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Movimientos</span>
  <h2>Inventario</h2>
  <%@ include file="_mensajes.jspf" %>
  <p class="ayuda"><strong>Producción:</strong> piezas de una tanda recién horneada.
    <strong>Merma:</strong> pan que no se vendió al cierre (resta).
    <c:if test="${rol eq 'ADMIN'}"><strong>Ajuste:</strong> diferencia del conteo físico, con motivo; usa un número negativo para restar.</c:if></p>

  <form method="post" action="${base}/inventario" class="form-grid">
    <label class="campo"><span>Tipo</span>
      <select name="tipo" required>
        <c:forEach var="t" items="${tipos}">
          <option value="${t}" ${form.tipo eq t.name() ? 'selected' : ''}>${t.etiqueta()}</option>
        </c:forEach>
      </select></label>
    <label class="campo"><span>Código del producto</span>
      <input name="codigo" list="lista-productos" required maxlength="20" autocomplete="off" autofocus
             value="<c:out value='${form.codigo}'/>"></label>
    <label class="campo"><span>Cantidad (piezas)</span>
      <input name="cantidad" type="number" step="1" required value="<c:out value='${form.cantidad}'/>"></label>
    <label class="campo"><span>Observación o motivo</span>
      <input name="observacion" maxlength="200" value="<c:out value='${form.observacion}'/>"
             placeholder="Tanda de la mañana / conteo físico"></label>
    <p><button class="boton principal" type="submit">Registrar</button></p>
  </form>
  <%@ include file="_productos-lista.jspf" %>

  <h3 class="subtitulo">Movimientos registrados</h3>
  <form method="get" action="${base}/inventario" class="fila-form">
    <label class="campo"><span>Desde</span><input type="date" name="desde" value="${periodo.desde()}"></label>
    <label class="campo"><span>Hasta</span><input type="date" name="hasta" value="${periodo.hasta()}"></label>
    <button class="boton" type="submit">Ver</button>
  </form>
  <table>
    <thead><tr><th>Fecha y hora</th><th>Tipo</th><th>Código</th><th>Producto</th><th class="der">Efecto</th>
      <th>Registró</th><th>Observación</th></tr></thead>
    <tbody>
    <c:forEach var="m" items="${movimientos}">
      <tr>
        <td><c:out value="${m.fechaHoraTexto()}"/></td>
        <td>${m.tipo().etiqueta()}</td>
        <td><c:out value="${m.codigo()}"/></td>
        <td><c:out value="${m.producto()}"/></td>
        <td class="der ${m.efecto() lt 0 ? 'alerta' : ''}">${m.efecto() gt 0 ? '+' : ''}${m.efecto()}</td>
        <td><c:out value="${m.usuario()}"/></td>
        <td><c:out value="${m.observacion()}"/></td>
      </tr>
    </c:forEach>
    <c:if test="${empty movimientos}"><tr><td colspan="7">No hay movimientos en el periodo.</td></tr></c:if>
    </tbody>
  </table>
</section>
<%@ include file="_pie.jspf" %>
