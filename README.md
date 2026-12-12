# Champurrado · Sistema de Gestión para Panadería

Java 21, Maven, MVC con Servlets y JSP, Tomcat 10.1 y MySQL 8 en línea (Clever Cloud, SSL obligatorio).
Proyecto de Ana Cristina Hernández García y Adrián Marcos Mezquite.

## 1. Base de datos

**Base nueva:** ejecuta `src/main/resources/db/schema.sql` y después `datos-demo.sql`.
`SHOW FULL TABLES;` debe mostrar 18 objetos (9 tablas y 9 vistas) y `SELECT COUNT(*) FROM productos;` debe dar 216.

**Base que ya tenías cargada (versión anterior):** ejecuta solo `db/migracion-001.sql`, una vez.
Agrega el rol PANADERO y la columna `ventas.monto_recibido`. No borra datos.

Los tres scripts empiezan con `SET NAMES utf8mb4`, así los acentos se guardan bien con cualquier cliente.

## 2. Compilar (IntelliJ)

Panel Maven: *Reload All Maven Projects* (descarga Apache POI la primera vez), luego Lifecycle → `clean` → `package`.
Se genera `target\panaderia.war`. `test` corre las pruebas JUnit.

## 3. Ejecutar en Tomcat 10.1 (Windows)

1. Detén Tomcat, borra `webapps\panaderia.war` y la carpeta `webapps\panaderia`, y copia el WAR nuevo a `webapps`.
2. En una ventana nueva de cmd (las comillas evitan problemas con `&`, `|` o `<` en las contraseñas):

```bat
set "DB_URL=jdbc:mysql://HOST:PUERTO/BASE?sslMode=REQUIRED"
set "DB_USER=usuario"
set "DB_PASSWORD=clave"
set "PANADERIA_DIR=C:\panaderia"
cd /d C:\tomcat\apache-tomcat-10.1.63\bin
catalina.bat run
```

`ADMIN_PASSWORD` (mínimo 8 caracteres) solo hace falta la primera vez, con la base sin usuarios: crea el usuario `admin`.

3. Abre `http://localhost:8080/panaderia/`.

En la consola debe aparecer `panaderia - Start completed.` (el pool se conectó a la base).
Recibos: `PANADERIA_DIR\recibos\recibo_V-000123.txt`. Registro de ventas: `PANADERIA_DIR\registro_ventas.xlsx`.
Si el Excel está abierto cuando se cobra, la venta se guarda igual y aparece un aviso.

## 4. Roles y rutas

| Ruta | Pantalla | ADMIN | CAJERO | PANADERO |
|---|---|---|---|---|
| `/` | Página pública con el pan disponible | público | público | público |
| `/menu` | Menú | ✓ | ✓ | ✓ |
| `/ventas`, `/recibo` | Cobro y recibo | ✓ | ✓ | |
| `/inventario` | Producción y merma (ajuste solo ADMIN) | ✓ | | ✓ |
| `/historial` | Ventas por fecha, reimpresión y cancelación | ✓ | | |
| `/productos`, `/usuarios` | Catálogo y personal | ✓ | | |
| `/compras`, `/proveedores` | Compras a proveedores | ✓ | | |
| `/reportes` | Corte, más vendidos, stock bajo, compras por proveedor, inventario valorizado (CSV y Excel) | ✓ | | |

`AuthFilter` revisa todas las rutas: una ruta nueva que no esté en su mapa de permisos queda solo para ADMIN.

## 5. Estructura

```
modelo/       records y clases de datos (Venta, LineaVenta, Carrito, Movimiento, Compra, Reportes...)
dao/          interfaces DAO, ConexionBD (Singleton con pool HikariCP), Sql (consultas y transacciones)
dao/jdbc/     implementaciones JDBC
servicio/     reglas de negocio; SalidaVenta -> ReciboTxt y RegistroVentasExcel
controlador/  servlets, AuthFilter, InicializadorListener
util/         Formatos, Rutas, Csv, Negocio
webapp/WEB-INF/vistas/  JSP;  webapp/static/css/editorial.css
src/test/java/          pruebas JUnit con DAO falsos
```

**Patrón:** MVC con DAO; `ConexionBD` es un Singleton. **Principio:** inversión de dependencias: los servicios
reciben interfaces DAO por el constructor y se prueban con DAO falsos, sin base de datos.

**Cobro seguro:** `VentaDAOJdbc.registrar` abre una transacción, bloquea los productos con `SELECT ... FOR UPDATE`,
relee precio y existencia de la base, valida y solo entonces inserta. Si dos cajas venden lo mismo a la vez,
una cobra y la otra recibe el mensaje de existencia insuficiente.

En las JSP se usa `${p.nombre()}` porque Tomcat 10.1 no reconoce los accesores de los `record` como propiedades.

## 6. Herramientas

`tools/generar_datos_demo.py` regenera `datos-demo.sql` (ejecutar desde la raíz del proyecto).
`tools/exportar_codigos.py` junta el código en `todos_los_codigos.txt`, sin `db.properties` (está en `.gitignore`).
