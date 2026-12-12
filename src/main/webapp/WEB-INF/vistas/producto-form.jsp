<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Producto"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">${p.id() == 0 ? 'Nuevo' : 'Editar'}</span>
  <h2>Producto</h2>
  <c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>
  <form method="post" action="${base}/productos" class="form-grid">
    <input type="hidden" name="accion" value="guardar">
    <input type="hidden" name="id" value="${p.id()}">
    <label class="campo"><span>Código</span>
      <input name="codigo" required maxlength="20" value="<c:out value='${p.codigo()}'/>"></label>
    <label class="campo"><span>Nombre</span>
      <input name="nombre" required maxlength="100" value="<c:out value='${p.nombre()}'/>"></label>
    <label class="campo"><span>Categoría</span>
      <select name="idCategoria" required>
        <option value="">Elegir</option>
        <c:forEach var="cat" items="${categorias}">
          <option value="${cat.id()}" ${cat.id() == p.idCategoria() ? 'selected' : ''}><c:out value="${cat.nombre()}"/></option>
        </c:forEach>
      </select></label>
    <label class="campo"><span>Precio de venta</span>
      <input name="precio" inputmode="decimal" required value="${p.precio()}"></label>
    <label class="campo"><span>Costo</span>
      <input name="costo" inputmode="decimal" value="${p.costo()}"></label>
    <label class="campo"><span>Stock mínimo</span>
      <input type="number" name="stockMinimo" min="0" required value="${p.stockMinimo() < 0 ? 0 : p.stockMinimo()}"></label>
    <label><input type="checkbox" name="activo" ${p.activo() ? 'checked' : ''}> Activo</label>
    <p>
      <button class="boton" type="submit">Guardar</button>
      <a class="boton" href="${base}/productos">Cancelar</a>
    </p>
  </form>
  <p>La existencia inicial de un producto nuevo se registra en Inventario, como ajuste.</p>
</section>
<%@ include file="_pie.jspf" %>