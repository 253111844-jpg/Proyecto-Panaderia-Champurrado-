<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Proveedores"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Compras</span>
  <h2>Proveedores</h2>
  <%@ include file="_mensajes.jspf" %>
  <p><a class="enlace" href="${base}/compras">Volver a compras</a></p>
  <table>
    <thead><tr><th>Proveedor</th><th>Teléfono</th><th>Estado</th><th></th></tr></thead>
    <tbody>
    <c:forEach var="p" items="${lista}">
      <tr class="${p.activo() ? '' : 'inactivo'}">
        <td><c:out value="${p.nombre()}"/></td>
        <td><c:out value="${p.telefono()}"/></td>
        <td>${p.activo() ? 'Activo' : 'Inactivo'}</td>
        <td>
          <a class="enlace" href="${base}/proveedores?editar=${p.id()}">Editar</a>
          <form method="post" action="${base}/proveedores" class="en-linea">
            <input type="hidden" name="accion" value="estado">
            <input type="hidden" name="id" value="${p.id()}">
            <input type="hidden" name="activo" value="${!p.activo()}">
            <button class="enlace" type="submit">${p.activo() ? 'Desactivar' : 'Activar'}</button>
          </form>
        </td>
      </tr>
    </c:forEach>
    </tbody>
  </table>

  <h3 class="subtitulo">${empty editado ? 'Nuevo proveedor' : 'Editar proveedor'}</h3>
  <form method="post" action="${base}/proveedores" class="form-grid">
    <input type="hidden" name="accion" value="guardar">
    <input type="hidden" name="id" value="${empty editado ? 0 : editado.id()}">
    <label class="campo"><span>Nombre</span>
      <input name="nombre" required maxlength="100" value="<c:out value='${editado.nombre()}'/>"></label>
    <label class="campo"><span>Teléfono (opcional)</span>
      <input name="telefono" maxlength="20" inputmode="tel" value="<c:out value='${editado.telefono()}'/>"></label>
    <c:if test="${not empty editado}">
      <label><input type="checkbox" name="activo" ${editado.activo() ? 'checked' : ''}> Activo</label>
    </c:if>
    <p><button class="boton principal" type="submit">Guardar</button>
      <c:if test="${not empty editado}"><a class="boton" href="${base}/proveedores">Cancelar</a></c:if></p>
  </form>
</section>
<%@ include file="_pie.jspf" %>
