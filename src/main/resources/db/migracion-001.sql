-- Migración 001: rol PANADERO y efectivo recibido en cada venta.
-- Ejecutar UNA sola vez sobre la base que ya tiene schema.sql y datos-demo.sql (no borra datos).
-- Una base nueva no la necesita: schema.sql ya incluye estos cambios.

-- Fuerza UTF-8 en esta conexión: sin esto, un cliente en latin1 guarda "CafÃ©" en lugar de "Café".
SET NAMES utf8mb4;

-- 1. Rol PANADERO: registra producción y merma, sin acceso a cobro ni reportes.
ALTER TABLE usuarios DROP CHECK chk_usuarios_rol;
ALTER TABLE usuarios
    ADD CONSTRAINT chk_usuarios_rol CHECK (rol IN ('ADMIN', 'CAJERO', 'PANADERO'));

-- 2. Efectivo recibido. Las ventas anteriores quedan en NULL (su recibo no muestra efectivo ni cambio).
ALTER TABLE ventas ADD COLUMN monto_recibido DECIMAL(10,2) NULL AFTER estado;
ALTER TABLE ventas
    ADD CONSTRAINT chk_ventas_monto CHECK (monto_recibido IS NULL OR monto_recibido >= 0);
