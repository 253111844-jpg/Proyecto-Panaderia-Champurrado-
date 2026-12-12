-- Esquema del Sistema de Gestión para Panadería, normalizado en 3FN. MySQL 8.x.
-- Base de datos en línea: el proveedor entrega la base ya creada, así que no hay CREATE DATABASE.
-- Ejecutar este script conectado a esa base (MySQL Workbench, DBeaver o mysql, con SSL).
-- El servidor suele estar en UTC: la aplicación fija -06:00 en cada conexión (ConexionBD).
-- Fechas en DATETIME (año de cuatro dígitos, R.0.1) e importes en DECIMAL(10,2) (R.0.2).
-- Ninguna llave foránea borra en cascada (R.0.4): los productos y usuarios se dan de baja con activo = FALSE.
-- El folio de una venta es su id_venta. Totales y existencias no se guardan: salen de las vistas.
-- Base ya creada con la versión anterior: ejecutar db/migracion-001.sql en lugar de este archivo.

-- Fuerza UTF-8 en esta conexión: sin esto, un cliente en latin1 guarda "CafÃ©" en lugar de "Café".
SET NAMES utf8mb4;

CREATE TABLE usuarios (
    id_usuario INT AUTO_INCREMENT PRIMARY KEY,
    nombre_completo VARCHAR(100) NOT NULL,
    usuario VARCHAR(50) NOT NULL UNIQUE,
    contrasena_hash VARCHAR(255) NOT NULL,
    rol VARCHAR(20) NOT NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ADMIN', 'CAJERO', 'PANADERO'))
);

CREATE TABLE categorias (
    id_categoria INT AUTO_INCREMENT PRIMARY KEY,
    nombre_categoria VARCHAR(60) NOT NULL UNIQUE,
    descripcion VARCHAR(150) NULL
);

-- 3FN: se omite stock_actual por ser un valor derivado de movimientos de inventario
CREATE TABLE productos (
    id_producto INT AUTO_INCREMENT PRIMARY KEY,
    id_categoria INT NOT NULL,
    codigo VARCHAR(20) NOT NULL UNIQUE,
    nombre VARCHAR(100) NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    costo_unitario DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    stock_minimo INT NOT NULL DEFAULT 0,
    activo BOOLEAN NOT NULL DEFAULT TRUE,
    CONSTRAINT fk_productos_categoria
        FOREIGN KEY (id_categoria) REFERENCES categorias(id_categoria),
    CONSTRAINT chk_productos_precio CHECK (precio_unitario >= 0),
    CONSTRAINT chk_productos_costo CHECK (costo_unitario >= 0),
    CONSTRAINT chk_productos_stock_min CHECK (stock_minimo >= 0)
);

CREATE TABLE proveedores (
    id_proveedor INT AUTO_INCREMENT PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL UNIQUE,
    telefono VARCHAR(20) NULL,
    activo BOOLEAN NOT NULL DEFAULT TRUE
);

-- 3FN: se omite total por ser derivable de detalle_compras
CREATE TABLE compras (
    id_compra INT AUTO_INCREMENT PRIMARY KEY,
    id_proveedor INT NOT NULL,
    id_usuario INT NOT NULL,
    folio VARCHAR(20) NOT NULL UNIQUE,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'RECIBIDA',
    CONSTRAINT fk_compras_proveedor
        FOREIGN KEY (id_proveedor) REFERENCES proveedores(id_proveedor),
    CONSTRAINT fk_compras_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    CONSTRAINT chk_compras_estado CHECK (estado IN ('RECIBIDA', 'CANCELADA')),
    INDEX idx_compras_fecha (fecha_hora)
);

CREATE TABLE detalle_compras (
    id_detalle_compra INT AUTO_INCREMENT PRIMARY KEY,
    id_compra INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    costo_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_dcompras_compra
        FOREIGN KEY (id_compra) REFERENCES compras(id_compra),
    CONSTRAINT fk_dcompras_producto
        FOREIGN KEY (id_producto) REFERENCES productos(id_producto),
    CONSTRAINT chk_dcompras_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_dcompras_costo CHECK (costo_unitario >= 0),
    CONSTRAINT uq_dcompra_producto UNIQUE (id_compra, id_producto)
);

-- 3FN: se omite total por ser derivable de detalle_ventas
CREATE TABLE ventas (
    id_venta INT AUTO_INCREMENT PRIMARY KEY,
    id_usuario INT NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    estado VARCHAR(20) NOT NULL DEFAULT 'COMPLETADA',
    -- Efectivo que entregó el cliente: dato capturado (no derivado), permite reimprimir el cambio.
    monto_recibido DECIMAL(10,2) NULL,
    CONSTRAINT fk_ventas_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    CONSTRAINT chk_ventas_estado CHECK (estado IN ('COMPLETADA', 'CANCELADA')),
    CONSTRAINT chk_ventas_monto CHECK (monto_recibido IS NULL OR monto_recibido >= 0),
    INDEX idx_ventas_fecha (fecha_hora)
);

CREATE TABLE detalle_ventas (
    id_detalle_venta INT AUTO_INCREMENT PRIMARY KEY,
    id_venta INT NOT NULL,
    id_producto INT NOT NULL,
    cantidad INT NOT NULL,
    precio_unitario DECIMAL(10,2) NOT NULL,
    CONSTRAINT fk_dventas_venta
        FOREIGN KEY (id_venta) REFERENCES ventas(id_venta),
    CONSTRAINT fk_dventas_producto
        FOREIGN KEY (id_producto) REFERENCES productos(id_producto),
    CONSTRAINT chk_dventas_cantidad CHECK (cantidad > 0),
    CONSTRAINT chk_dventas_precio CHECK (precio_unitario >= 0),
    CONSTRAINT uq_dventa_producto UNIQUE (id_venta, id_producto)
);

-- AGREGADO: producción, merma y ajuste (entrevista, bloque 4; requisito R.2).
-- Sin esta tabla el stock solo contaría compras y ventas, y el pan que se hornea en la panadería no sumaría.
-- PRODUCCION y MERMA llevan cantidad positiva; AJUSTE puede ser negativo.
CREATE TABLE movimientos_inventario (
    id_movimiento INT AUTO_INCREMENT PRIMARY KEY,
    id_producto INT NOT NULL,
    id_usuario INT NOT NULL,
    tipo_movimiento VARCHAR(20) NOT NULL,
    cantidad INT NOT NULL,
    fecha_hora DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
    observacion VARCHAR(200) NULL,
    CONSTRAINT fk_mov_producto
        FOREIGN KEY (id_producto) REFERENCES productos(id_producto),
    CONSTRAINT fk_mov_usuario
        FOREIGN KEY (id_usuario) REFERENCES usuarios(id_usuario),
    CONSTRAINT chk_mov_tipo CHECK (tipo_movimiento IN ('PRODUCCION', 'MERMA', 'AJUSTE')),
    CONSTRAINT chk_mov_cantidad CHECK (cantidad <> 0 AND (tipo_movimiento = 'AJUSTE' OR cantidad > 0)),
    INDEX idx_mov_fecha (fecha_hora)
);

-- Vistas para obtener totales y existencias sin redundancia en tablas base
CREATE VIEW v_compras_totales AS
SELECT
    c.id_compra,
    c.id_proveedor,
    c.id_usuario,
    c.folio,
    c.fecha_hora,
    c.estado,
    COALESCE(SUM(dc.cantidad * dc.costo_unitario), 0.00) AS total
FROM compras c
LEFT JOIN detalle_compras dc ON dc.id_compra = c.id_compra
GROUP BY c.id_compra, c.id_proveedor, c.id_usuario, c.folio, c.fecha_hora, c.estado;

CREATE VIEW v_ventas_totales AS
SELECT
    v.id_venta,
    v.id_usuario,
    v.fecha_hora,
    v.estado,
    COALESCE(SUM(dv.cantidad * dv.precio_unitario), 0.00) AS total
FROM ventas v
LEFT JOIN detalle_ventas dv ON dv.id_venta = v.id_venta
GROUP BY v.id_venta, v.id_usuario, v.fecha_hora, v.estado;

-- Existencia = compras recibidas + movimientos (merma resta) - ventas no canceladas
CREATE VIEW v_stock_productos AS
SELECT
    p.id_producto,
    p.codigo,
    p.nombre,
    COALESCE(comp.total_comprado, 0) + COALESCE(mov.total_movido, 0) - COALESCE(vent.total_vendido, 0) AS stock_actual,
    p.stock_minimo
FROM productos p
LEFT JOIN (
    SELECT dc.id_producto, SUM(dc.cantidad) AS total_comprado
    FROM detalle_compras dc
    JOIN compras c ON c.id_compra = dc.id_compra
    WHERE c.estado = 'RECIBIDA'
    GROUP BY dc.id_producto
) comp ON comp.id_producto = p.id_producto
LEFT JOIN (
    SELECT m.id_producto,
           SUM(CASE m.tipo_movimiento WHEN 'MERMA' THEN -m.cantidad ELSE m.cantidad END) AS total_movido
    FROM movimientos_inventario m
    GROUP BY m.id_producto
) mov ON mov.id_producto = p.id_producto
LEFT JOIN (
    SELECT dv.id_producto, SUM(dv.cantidad) AS total_vendido
    FROM detalle_ventas dv
    JOIN ventas v ON v.id_venta = dv.id_venta
    WHERE v.estado <> 'CANCELADA'
    GROUP BY dv.id_producto
) vent ON vent.id_producto = p.id_producto;

-- Reportes (solo lectura)
CREATE VIEW v_detalle_ventas AS
SELECT id_detalle_venta, id_venta, id_producto, cantidad, precio_unitario,
       cantidad * precio_unitario AS subtotal
FROM detalle_ventas;

CREATE VIEW v_corte_diario AS
SELECT DATE(v.fecha_hora) AS fecha, v.id_usuario,
       COUNT(DISTINCT v.id_venta) AS num_ventas,
       SUM(dv.cantidad * dv.precio_unitario) AS total_vendido,
       SUM(dv.cantidad) AS piezas_vendidas
FROM ventas v
JOIN detalle_ventas dv ON dv.id_venta = v.id_venta
WHERE v.estado = 'COMPLETADA'
GROUP BY DATE(v.fecha_hora), v.id_usuario;

CREATE VIEW v_mas_vendidos AS
SELECT p.id_producto, p.codigo, p.nombre,
       SUM(dv.cantidad) AS piezas, SUM(dv.cantidad * dv.precio_unitario) AS importe
FROM detalle_ventas dv
JOIN ventas v    ON v.id_venta = dv.id_venta AND v.estado = 'COMPLETADA'
JOIN productos p ON p.id_producto = dv.id_producto
GROUP BY p.id_producto, p.codigo, p.nombre;

CREATE VIEW v_stock_bajo AS
SELECT s.id_producto, s.codigo, s.nombre, s.stock_actual, s.stock_minimo
FROM v_stock_productos s
JOIN productos p ON p.id_producto = s.id_producto
WHERE p.activo = TRUE AND s.stock_actual <= s.stock_minimo;

CREATE VIEW v_compras_proveedor AS
SELECT pr.id_proveedor, pr.nombre,
       COUNT(DISTINCT c.id_compra) AS num_compras,
       COALESCE(SUM(dc.cantidad * dc.costo_unitario), 0.00) AS total_comprado
FROM proveedores pr
LEFT JOIN compras c ON c.id_proveedor = pr.id_proveedor AND c.estado = 'RECIBIDA'
LEFT JOIN detalle_compras dc ON dc.id_compra = c.id_compra
GROUP BY pr.id_proveedor, pr.nombre;

CREATE VIEW v_inventario_valorizado AS
SELECT s.id_producto, s.codigo, s.nombre, s.stock_actual, p.costo_unitario,
       s.stock_actual * p.costo_unitario AS valor_costo
FROM v_stock_productos s
JOIN productos p ON p.id_producto = s.id_producto
WHERE p.activo = TRUE;

-- Categorías mencionadas en la entrevista (bloque 3).
-- No se siembra ningún usuario con acceso: el administrador inicial lo crea la aplicación en el primer arranque.
INSERT INTO categorias (nombre_categoria, descripcion) VALUES
    ('Pan blanco',            'Bolillo, telera, baguette'),
    ('Pan dulce',             'Conchas, cuernitos, orejas, donas, mantecadas, empanadas'),
    ('Repostería y pasteles', 'Rebanadas, gelatinas, flanes'),
    ('Complementos',          'Leche, café para llevar, refrescos');
