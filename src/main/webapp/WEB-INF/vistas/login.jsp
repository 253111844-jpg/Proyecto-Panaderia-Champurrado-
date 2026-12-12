<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title>Acceso · <c:out value="${negocio}"/></title>
  <link href="https://fonts.googleapis.com/css2?family=Fraunces:wght@500&family=Inter:wght@400;500&display=swap" rel="stylesheet">
  <link rel="icon" type="image/png" href="${base}/static/img/favicon.png">
  <link rel="stylesheet" href="${base}/static/css/editorial.css">
</head>
<body>
<div class="acceso">
<img class="acceso-foto" src="${base}/static/img/login.jpg" alt="Fachada de la panadería" width="482" height="636">
<main class="panel">
  <img class="logo-panel" src="${base}/static/img/logo.png" alt="" width="204" height="160">
  <span class="etiqueta"><c:out value="${negocio}"/> · Acceso del personal</span>
  <h1 class="titulo-panel">Iniciar sesión</h1>
  <c:if test="${not empty error}"><p class="error"><c:out value="${error}"/></p></c:if>
  <form method="post" action="${base}/login">
    <label class="campo"><span>Usuario</span><input name="usuario" required autofocus autocomplete="username"></label>
    <label class="campo"><span>Contraseña</span><input type="password" name="clave" required autocomplete="current-password"></label>
    <button class="boton" type="submit">Ingresar</button>
  </form>
  <p><a href="${base}/">Volver al inicio</a></p>
</main>
</div>
</body>
</html>
