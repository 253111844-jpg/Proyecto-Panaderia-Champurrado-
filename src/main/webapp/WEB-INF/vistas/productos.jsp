<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="titulo" value="Productos"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Catálogo</span>
  <h2>Productos</h2>
  <%@ include file="_mensajes.jspf" %>
  <form method="get" action="${base}/productos" class="fila-form">
    <label class="campo"><span>Buscar por código o nombre</span>
      <input name="q" value="<c:out value='${q}'/>"></label>
    <label><input type="checkbox" name="inactivos" value="1" ${inactivos ? 'checked' : ''}> Mostrar inactivos</label>
    <button class="boton" type="submit">Buscar</button>
    <a class="boton" href="${base}/productos?accion=nuevo">Nuevo producto</a>
  </form>
  <table class="tabla">
    <thead><tr><th>Código</th><th>Producto</th><th>Categoría</th><th class="der">Precio</th>
      <th class="der">Costo</th><th class="der">Stock / mín.</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="p" items="${productos}">
        <tr class="${p.activo() ? '' : 'inactivo'}">
          <td><c:out value="${p.codigo()}"/></td>
          <td><c:out value="${p.nombre()}"/></td>
          <td><c:out value="${p.categoria()}"/></td>
          <td class="der"><fmt:formatNumber value="${p.precio()}" pattern="$#,##0.00"/></td>
          <td class="der"><fmt:formatNumber value="${p.costo()}" pattern="$#,##0.00"/></td>
          <td class="der ${p.stockBajo() ? 'alerta' : ''}"><c:out value="${p.stock()}"/> / <c:out value="${p.stockMinimo()}"/></td>
          <td>
            <a class="enlace" href="${base}/productos?accion=editar&id=${p.id()}">Editar</a>
            <form method="post" action="${base}/productos" class="en-linea">
              <input type="hidden" name="accion" value="estado">
              <input type="hidden" name="id" value="${p.id()}">
              <input type="hidden" name="activo" value="${!p.activo()}">
              <button class="enlace" type="submit">${p.activo() ? 'Desactivar' : 'Activar'}</button>
            </form>
          </td>
        </tr>
      </c:forEach>
      <c:if test="${empty productos}"><tr><td colspan="7">Sin resultados.</td></tr></c:if>
    </tbody>
  </table>
</section>
<%@ include file="_pie.jspf" %>