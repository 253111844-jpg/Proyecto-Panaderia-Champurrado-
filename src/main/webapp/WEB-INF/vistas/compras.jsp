<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Compras"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Proveedores</span>
  <h2>Compras</h2>
  <%@ include file="_mensajes.jspf" %>
  <p><a class="enlace" href="${base}/proveedores">Administrar proveedores</a></p>

  <h3 class="subtitulo">Nueva compra</h3>
  <form method="post" action="${base}/compras" class="fila-form">
    <input type="hidden" name="accion" value="agregar">
    <label class="campo"><span>Código</span>
      <input name="codigo" list="lista-productos" required maxlength="20" autocomplete="off"
             value="<c:out value='${form.codigo}'/>"></label>
    <label class="campo corto"><span>Cantidad</span>
      <input name="cantidad" type="number" min="1" required value="<c:out value='${form.cantidad}'/>"></label>
    <label class="campo corto"><span>Costo unitario</span>
      <input name="costo" type="number" min="0" step="0.01" required value="<c:out value='${form.costo}'/>"></label>
    <button class="boton" type="submit">Agregar</button>
  </form>
  <%@ include file="_productos-lista.jspf" %>

  <c:if test="${not captura.vacia}">
    <table>
      <thead><tr><th>Código</th><th>Producto</th><th class="der">Cantidad</th><th class="der">Costo</th>
        <th class="der">Subtotal</th><th></th></tr></thead>
      <tbody>
      <c:forEach var="l" items="${captura.lineas}">
        <tr>
          <td><c:out value="${l.codigo()}"/></td>
          <td><c:out value="${l.nombre()}"/></td>
          <td class="der">${l.cantidad()}</td>
          <td class="der"><fmt:formatNumber value="${l.costoUnitario()}" pattern="$#,##0.00"/></td>
          <td class="der"><fmt:formatNumber value="${l.subtotal()}" pattern="$#,##0.00"/></td>
          <td>
            <form method="post" action="${base}/compras" class="en-linea">
              <input type="hidden" name="accion" value="quitar"><input type="hidden" name="id" value="${l.idProducto()}">
              <button class="enlace" type="submit">Quitar</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      </tbody>
    </table>
    <p class="total-grande">Total <fmt:formatNumber value="${captura.total}" pattern="$#,##0.00"/></p>
    <form method="post" action="${base}/compras" class="fila-form">
      <input type="hidden" name="accion" value="registrar">
      <label class="campo"><span>Proveedor</span>
        <select name="idProveedor" required>
          <option value="">Elegir</option>
          <c:forEach var="pr" items="${proveedores}">
            <option value="${pr.id()}" ${form.idProveedor eq pr.id() ? 'selected' : ''}><c:out value="${pr.nombre()}"/></option>
          </c:forEach>
        </select></label>
      <label class="campo"><span>Folio de la nota o factura</span>
        <input name="folio" required maxlength="20" value="<c:out value='${form.folio}'/>"></label>
      <button class="boton principal" type="submit">Registrar compra</button>
    </form>
    <form method="post" action="${base}/compras" onsubmit="return confirm('¿Descartar la captura?');">
      <input type="hidden" name="accion" value="vaciar">
      <button class="enlace" type="submit">Descartar captura</button>
    </form>
  </c:if>

  <h3 class="subtitulo">Compras registradas</h3>
  <form method="get" action="${base}/compras" class="fila-form">
    <label class="campo"><span>Desde</span><input type="date" name="desde" value="${periodo.desde()}"></label>
    <label class="campo"><span>Hasta</span><input type="date" name="hasta" value="${periodo.hasta()}"></label>
    <button class="boton" type="submit">Ver</button>
  </form>
  <table>
    <thead><tr><th>Folio</th><th>Fecha y hora</th><th>Proveedor</th><th>Registró</th><th class="der">Total</th>
      <th>Estado</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="cm" items="${lista}">
      <tr class="${cm.cancelada() ? 'inactivo' : ''}">
        <td><c:out value="${cm.folio()}"/></td>
        <td><c:out value="${cm.fechaHoraTexto()}"/></td>
        <td><c:out value="${cm.proveedor()}"/></td>
        <td><c:out value="${cm.usuario()}"/></td>
        <td class="der"><fmt:formatNumber value="${cm.total()}" pattern="$#,##0.00"/></td>
        <td><c:out value="${cm.estado()}"/></td>
        <td>
          <c:if test="${not cm.cancelada()}">
            <form method="post" action="${base}/compras" class="en-linea"
                  onsubmit="return confirm('¿Cancelar la compra? Su mercancía dejará de sumar a la existencia.');">
              <input type="hidden" name="accion" value="cancelar"><input type="hidden" name="id" value="${cm.id()}">
              <button class="enlace peligro" type="submit">Cancelar</button>
            </form>
          </c:if>
        </td>
      </tr>
    </c:forEach>
    <c:if test="${empty lista}"><tr><td colspan="7">No hay compras en el periodo.</td></tr></c:if>
    </tbody>
  </table>
</section>
<%@ include file="_pie.jspf" %>
