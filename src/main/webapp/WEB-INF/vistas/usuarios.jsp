<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="titulo" value="Usuarios"/>
<%@ include file="_cabecera.jspf" %>
<section class="seccion">
  <span class="etiqueta">Personal</span>
  <h2>Usuarios</h2>
  <%@ include file="_mensajes.jspf" %>
  <p class="ayuda">CAJERO cobra; PANADERO registra producción y merma; ADMIN tiene acceso a todo.</p>

  <table class="tabla">
    <thead><tr><th>Usuario</th><th>Nombre</th><th>Rol</th><th>Estado</th><th></th></tr></thead>
    <tbody>
      <c:forEach var="u" items="${lista}">
        <tr class="${u.activo() ? '' : 'inactivo'}">
          <td><c:out value="${u.usuario()}"/></td>
          <td><c:out value="${u.nombreCompleto()}"/></td>
          <td><c:out value="${u.rol()}"/></td>
          <td>${u.activo() ? 'Activo' : 'Inactivo'}</td>
          <td><a class="enlace" href="${base}/usuarios?editar=${u.id()}">Editar</a></td>
        </tr>
      </c:forEach>
    </tbody>
  </table>

  <c:choose>
    <c:when test="${not empty editado}">
      <h3 class="subtitulo">Editar <c:out value="${editado.usuario()}"/></h3>
      <form method="post" action="${base}/usuarios" class="form-grid">
        <input type="hidden" name="accion" value="actualizar">
        <input type="hidden" name="id" value="${editado.id()}">
        <label class="campo"><span>Nombre completo</span>
          <input name="nombre" required maxlength="100" value="<c:out value='${editado.nombreCompleto()}'/>"></label>
        <label class="campo"><span>Rol</span>
          <select name="rol">
            <option value="ADMIN" ${editado.rol().name() eq 'ADMIN' ? 'selected' : ''}>ADMIN</option>
            <option value="CAJERO" ${editado.rol().name() eq 'CAJERO' ? 'selected' : ''}>CAJERO</option>
            <option value="PANADERO" ${editado.rol().name() eq 'PANADERO' ? 'selected' : ''}>PANADERO</option>
          </select></label>
        <label><input type="checkbox" name="activo" ${editado.activo() ? 'checked' : ''}> Activo</label>
        <p><button class="boton" type="submit">Guardar</button>
           <a class="boton" href="${base}/usuarios">Cancelar</a></p>
      </form>
      <h3 class="subtitulo">Nueva contraseña</h3>
      <form method="post" action="${base}/usuarios" class="fila-form">
        <input type="hidden" name="accion" value="clave">
        <input type="hidden" name="id" value="${editado.id()}">
        <label class="campo"><span>Contraseña (mínimo 8 caracteres)</span>
          <input type="password" name="clave" minlength="8" required autocomplete="new-password"></label>
        <button class="boton" type="submit">Cambiar contraseña</button>
      </form>
    </c:when>
    <c:otherwise>
      <h3 class="subtitulo">Nuevo usuario</h3>
      <form method="post" action="${base}/usuarios" class="form-grid">
        <input type="hidden" name="accion" value="crear">
        <label class="campo"><span>Nombre completo</span><input name="nombre" required maxlength="100"></label>
        <label class="campo"><span>Usuario</span><input name="usuario" required maxlength="50" autocomplete="off"></label>
        <label class="campo"><span>Contraseña (mínimo 8 caracteres)</span>
          <input type="password" name="clave" minlength="8" required autocomplete="new-password"></label>
        <label class="campo"><span>Rol</span>
          <select name="rol"><option value="CAJERO">CAJERO</option><option value="PANADERO">PANADERO</option><option value="ADMIN">ADMIN</option></select></label>
        <p><button class="boton" type="submit">Crear usuario</button></p>
      </form>
    </c:otherwise>
  </c:choose>
</section>
<%@ include file="_pie.jspf" %>