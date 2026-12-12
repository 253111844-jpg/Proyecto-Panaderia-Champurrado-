<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Cobrar"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Punto de venta</span>
  <h2>Cobrar</h2>
  <%@ include file="_mensajes.jspf" %>
  <c:if test="${not empty ultimaId}">
    <p><a class="enlace" href="${base}/recibo?id=${ultimaId}">Ver o imprimir el recibo de la última venta</a></p>
  </c:if>

  <div class="pos">
    <div>
      <h3 class="subtitulo">Agregar producto</h3>
      <form method="post" action="${base}/ventas" class="fila-form">
        <input type="hidden" name="accion" value="agregar">
        <label class="campo"><span>Código</span>
          <input name="codigo" required autofocus autocomplete="off" maxlength="20" placeholder="PB001"></label>
        <label class="campo corto"><span>Cantidad</span>
          <input name="cantidad" type="number" min="1" max="999" value="1" required></label>
        <button class="boton" type="submit">Agregar</button>
      </form>

      <form method="get" action="${base}/ventas" class="fila-form">
        <label class="campo"><span>Buscar por nombre o código</span>
          <input name="q" value="<c:out value='${q}'/>" autocomplete="off" placeholder="concha"></label>
        <button class="boton" type="submit">Buscar</button>
      </form>

      <c:if test="${not empty q}">
        <table>
          <thead><tr><th>Código</th><th>Producto</th><th class="der">Precio</th><th class="der">Hay</th><th></th></tr></thead>
          <tbody>
          <c:forEach var="p" items="${resultados}">
            <tr>
              <td><c:out value="${p.codigo()}"/></td>
              <td><c:out value="${p.nombre()}"/></td>
              <td class="der"><fmt:formatNumber value="${p.precio()}" pattern="$#,##0.00"/></td>
              <td class="der ${p.stock() le 0 ? 'alerta' : ''}">${p.stock()}</td>
              <td>
                <form method="post" action="${base}/ventas" class="en-linea">
                  <input type="hidden" name="accion" value="agregar">
                  <input type="hidden" name="id" value="${p.id()}">
                  <input type="hidden" name="q" value="<c:out value='${q}'/>">
                  <button class="enlace" type="submit" ${p.stock() le 0 ? 'disabled' : ''}>Agregar</button>
                </form>
              </td>
            </tr>
          </c:forEach>
          <c:if test="${empty resultados}"><tr><td colspan="5">Sin resultados.</td></tr></c:if>
          </tbody>
        </table>
      </c:if>
    </div>

    <div class="caja">
      <h3 class="subtitulo">Venta actual</h3>
      <c:choose>
        <c:when test="${carrito.vacio}">
          <p>El carrito está vacío. Captura un código y presiona Enter.</p>
        </c:when>
        <c:otherwise>
          <table>
            <thead><tr><th>Producto</th><th class="der">Cant.</th><th class="der">Importe</th><th></th></tr></thead>
            <tbody>
            <c:forEach var="l" items="${carrito.lineas}">
              <tr>
                <td><c:out value="${l.nombre()}"/><br><small><fmt:formatNumber value="${l.precioUnitario()}" pattern="$#,##0.00"/> c/u</small></td>
                <td class="der">
                  <form method="post" action="${base}/ventas" class="en-linea">
                    <input type="hidden" name="accion" value="agregar"><input type="hidden" name="id" value="${l.idProducto()}">
                    <input type="hidden" name="cantidad" value="-1">
                    <button class="enlace" type="submit" aria-label="Quitar una pieza">−</button>
                  </form>
                  ${l.cantidad()}
                  <form method="post" action="${base}/ventas" class="en-linea">
                    <input type="hidden" name="accion" value="agregar"><input type="hidden" name="id" value="${l.idProducto()}">
                    <button class="enlace" type="submit" aria-label="Agregar una pieza">+</button>
                  </form>
                </td>
                <td class="der"><fmt:formatNumber value="${l.subtotal()}" pattern="$#,##0.00"/></td>
                <td>
                  <form method="post" action="${base}/ventas" class="en-linea">
                    <input type="hidden" name="accion" value="quitar"><input type="hidden" name="id" value="${l.idProducto()}">
                    <button class="enlace" type="submit">Quitar</button>
                  </form>
                </td>
              </tr>
            </c:forEach>
            </tbody>
          </table>
          <p class="total-grande">Total <fmt:formatNumber value="${carrito.total}" pattern="$#,##0.00"/>
            <small>(${carrito.piezas} ${carrito.piezas eq 1 ? 'pieza' : 'piezas'})</small></p>

          <form method="post" action="${base}/ventas" class="cobro" data-total="${carrito.total}">
            <input type="hidden" name="accion" value="cobrar">
            <label class="campo"><span>Efectivo recibido</span>
              <input id="monto" name="monto" type="number" step="0.01" min="0" inputmode="decimal" required></label>
            <p>Cambio: <strong id="cambio">—</strong></p>
            <button class="boton principal" type="submit">Cobrar</button>
          </form>
          <form method="post" action="${base}/ventas" onsubmit="return confirm('¿Vaciar el carrito?');">
            <input type="hidden" name="accion" value="vaciar">
            <button class="enlace" type="submit">Vaciar carrito</button>
          </form>
        </c:otherwise>
      </c:choose>
    </div>
  </div>
</section>
<script>
  // Muestra el cambio mientras se captura el efectivo. El servidor vuelve a validar al cobrar.
  (function () {
    var f = document.querySelector('.cobro');
    if (!f) { return; }
    var total = parseFloat(f.dataset.total), monto = document.getElementById('monto'), cambio = document.getElementById('cambio');
    monto.addEventListener('input', function () {
      var v = parseFloat(monto.value);
      cambio.textContent = isNaN(v) ? '—' : (v < total ? 'faltan $' + (total - v).toFixed(2) : '$' + (v - total).toFixed(2));
    });
  })();
</script>
<%@ include file="_pie.jspf" %>
