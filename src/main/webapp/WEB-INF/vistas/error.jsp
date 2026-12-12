<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<c:set var="codigo" value="${requestScope['jakarta.servlet.error.status_code']}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Aviso · <c:out value="${negocio}"/></title>
  <link rel="icon" type="image/png" href="${base}/static/img/favicon.png">
  <link rel="stylesheet" href="${base}/static/css/editorial.css">
</head>
<body>
<main class="panel">
  <span class="etiqueta">Código ${codigo}</span>
  <h1 class="titulo-panel">
    <c:choose>
      <c:when test="${codigo eq 403}">No tienes permiso para esta sección</c:when>
      <c:when test="${codigo eq 404}">No encontramos la página</c:when>
      <c:otherwise>Algo salió mal</c:otherwise>
    </c:choose>
  </h1>
  <p>
    <c:choose>
      <c:when test="${codigo eq 403}">Tu usuario no tiene acceso a esta pantalla. Si lo necesitas, pídelo al administrador.</c:when>
      <c:when test="${codigo eq 404}">Revisa la dirección o vuelve al menú.</c:when>
      <c:otherwise>Puede ser un problema de conexión con la base de datos. Intenta de nuevo; si sigue, avisa al administrador.</c:otherwise>
    </c:choose>
  </p>
  <p><a class="boton" href="${base}/menu">Ir al menú</a></p>
</main>
</body>
</html>
