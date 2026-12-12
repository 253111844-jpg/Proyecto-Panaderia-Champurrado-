<%@ page contentType="text/html;charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<fmt:setLocale value="es_MX"/>
<c:set var="base" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="es">
<head>
  <meta charset="UTF-8">
  <meta name="viewport" content="width=device-width, initial-scale=1">
  <title><c:out value="${negocio}"/> · Villa de Tezontepec</title>
  <link rel="preconnect" href="https://fonts.googleapis.com">
  <link href="https://fonts.googleapis.com/css2?family=Fraunces:ital,wght@0,500;1,400&family=Inter:wght@400;500&display=swap" rel="stylesheet">
  <link rel="icon" type="image/png" href="${base}/static/img/favicon.png">
  <link rel="stylesheet" href="${base}/static/css/editorial.css">
</head>
<body>
<div class="contenedor">
  <header class="barra">
    <a class="marca" href="${base}/"><img class="logo" src="${base}/static/img/logo.png" alt="" width="204" height="160"><c:out value="${negocio}"/></a>
    <a class="etiqueta" href="${base}/login">Acceso del personal</a>
  </header>

  <section class="hero">
    <div>
      <span class="etiqueta">Villa de Tezontepec, Hidalgo</span>
      <h1>Pan de cada día, horneado en tandas.</h1>
      <p>Los panaderos entran a las 4:30 a. m. a preparar la primera tanda. El resto del día se hornea a mediodía y a media tarde.</p>
      <a class="boton" href="#pan-del-dia">Ver el pan del día</a>
    </div>
    <div class="figura">
      <img class="foto" src="${base}/static/img/portada.jpg" alt="Bolillos recién horneados" width="900" height="1200" fetchpriority="high">
      <div class="sello"><span class="etiqueta">Horario</span><br>Todos los días, de 6:30 a. m. a 9:30 p. m.</div>
    </div>
  </section>

  <blockquote class="cita">Primero el bolillo para el camino al trabajo; por la tarde, el pan dulce para la cena.</blockquote>

  <div id="pan-del-dia">
    <c:forEach var="entrada" items="${catalogo}" varStatus="s">
      <section class="seccion">
        <span class="etiqueta">0${s.count} / Disponible hoy</span>
        <h2><c:out value="${entrada.key}"/></h2>
        <%-- Foto por categoría, reconocida por el inicio del nombre (sin foto, se muestra solo la lista). --%>
        <c:choose>
          <c:when test="${fn:startsWith(entrada.key, 'Pan blanco')}"><c:set var="foto" value="cat-pan-blanco.jpg"/></c:when>
          <c:when test="${fn:startsWith(entrada.key, 'Pan dulce')}"><c:set var="foto" value="cat-pan-dulce.jpg"/></c:when>
          <c:when test="${fn:startsWith(entrada.key, 'Reposter')}"><c:set var="foto" value="cat-reposteria.jpg"/></c:when>
          <c:when test="${fn:startsWith(entrada.key, 'Complementos')}"><c:set var="foto" value="cat-complementos.jpg"/></c:when>
          <c:otherwise><c:set var="foto" value=""/></c:otherwise>
        </c:choose>
        <div class="${empty foto ? '' : 'categoria'}">
        <c:if test="${not empty foto}">
          <img class="foto-categoria" src="${base}/static/img/${foto}" alt="<c:out value='${entrada.key}'/>" width="800" height="600" loading="lazy">
        </c:if>
        <div class="lista">
          <c:forEach var="p" items="${entrada.value}">
            <div class="item">
              <span><c:out value="${p.nombre()}"/></span>
              <span class="precio"><fmt:formatNumber value="${p.precio()}" pattern="$#,##0.00"/></span>
            </div>
          </c:forEach>
        </div>
        </div>
      </section>
    </c:forEach>
    <c:if test="${empty catalogo}"><p class="error">El catálogo no está disponible por el momento.</p></c:if>
  </div>

  <section class="seccion proceso">
    <div><span class="etiqueta">0${fn:length(catalogo) + 1} / El proceso</span><h2>Tres tandas al día</h2></div>
    <div>
      <div class="paso"><img class="foto-paso" src="${base}/static/img/tanda-temprano.jpg" alt="Panadero sacando pan del horno" width="800" height="600" loading="lazy"><div><span class="etiqueta">Temprano</span><p>La primera tanda sale antes de abrir, para quienes pasan por su bolillo camino al trabajo o a la escuela.</p></div></div>
      <div class="paso"><img class="foto-paso" src="${base}/static/img/tanda-mediodia.jpg" alt="Charolas de pan dulce entrando al horno" width="800" height="600" loading="lazy"><div><span class="etiqueta">Mediodía</span><p>La segunda tanda repone el pan dulce y las piezas que más se vendieron en la mañana.</p></div></div>
      <div class="paso"><img class="foto-paso" src="${base}/static/img/tanda-tarde.jpg" alt="Cuernitos en bolsa de papel" width="800" height="600" loading="lazy"><div><span class="etiqueta">Media tarde</span><p>La tercera tanda llega para la hora en que las familias regresan a cenar.</p></div></div>
    </div>
  </section>
  <footer class="pie"><c:out value="${negocio}"/> · Villa de Tezontepec, Hidalgo.</footer>
</div>
</body>
</html>
