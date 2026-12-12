-- Datos de ejemplo para pruebas. Precios, costos, existencias y proveedores son ficticios:
-- reemplazar por los reales del negocio. Generado por tools/generar_datos_demo.py.
-- Ejecutar después de schema.sql, conectado a la misma base.

-- Fuerza UTF-8 en esta conexión: sin esto, un cliente en latin1 guarda "CafÃ©" en lugar de "Café".
SET NAMES utf8mb4;

INSERT INTO proveedores (nombre, telefono) VALUES
  ('Harinera local', NULL), ('Lácteos y huevo', NULL), ('Abarrotes mayoreo', NULL),
  ('Bebidas y refrescos', NULL), ('Empaques y desechables', NULL), ('Insumos de repostería', NULL);

-- Usuario inactivo que solo figura como autor de la carga inicial. No puede iniciar sesión.
INSERT INTO usuarios (nombre_completo, usuario, contrasena_hash, rol, activo)
VALUES ('Carga inicial', 'sistema', '!', 'ADMIN', FALSE);

INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, costo_unitario, stock_minimo, activo) VALUES
  (1, 'PB001', 'Bolillo', 3.00, 1.80, 23, TRUE),
  (1, 'PB002', 'Bolillo integral', 3.60, 2.16, 12, TRUE),
  (1, 'PB003', 'Bolillo con semillas', 3.90, 2.34, 27, TRUE),
  (1, 'PB004', 'Bolillo grande', 4.20, 2.52, 5, TRUE),
  (1, 'PB005', 'Bolillo mini', 1.80, 1.08, 7, TRUE),
  (1, 'PB006', 'Telera', 3.50, 2.10, 36, TRUE),
  (1, 'PB007', 'Telera integral', 4.20, 2.52, 8, TRUE),
  (1, 'PB008', 'Telera con semillas', 4.55, 2.73, 25, TRUE),
  (1, 'PB009', 'Telera grande', 4.90, 2.94, 6, TRUE),
  (1, 'PB010', 'Telera mini', 2.10, 1.26, 34, TRUE),
  (1, 'PB011', 'Baguette', 18.00, 10.80, 16, TRUE),
  (1, 'PB012', 'Baguette integral', 21.60, 12.96, 5, TRUE),
  (1, 'PB013', 'Baguette con semillas', 23.40, 14.04, 8, TRUE),
  (1, 'PB014', 'Baguette grande', 25.20, 15.12, 30, TRUE),
  (1, 'PB015', 'Baguette mini', 10.80, 6.48, 29, TRUE),
  (1, 'PB016', 'Birote', 4.00, 2.40, 6, TRUE),
  (1, 'PB017', 'Birote integral', 4.80, 2.88, 17, TRUE),
  (1, 'PB018', 'Birote con semillas', 5.20, 3.12, 8, TRUE),
  (1, 'PB019', 'Birote grande', 5.60, 3.36, 29, TRUE),
  (1, 'PB020', 'Birote mini', 2.40, 1.44, 6, TRUE),
  (1, 'PB021', 'Pan de caja', 38.00, 22.80, 10, TRUE),
  (1, 'PB022', 'Pan de caja integral', 45.60, 27.36, 16, TRUE),
  (1, 'PB023', 'Pan de caja con semillas', 49.40, 29.64, 6, TRUE),
  (1, 'PB024', 'Pan de caja grande', 53.20, 31.92, 27, TRUE),
  (1, 'PB025', 'Pan de caja mini', 22.80, 13.68, 5, TRUE),
  (1, 'PB026', 'Ciabatta', 16.00, 9.60, 16, TRUE),
  (1, 'PB027', 'Ciabatta integral', 19.20, 11.52, 5, TRUE),
  (1, 'PB028', 'Ciabatta con semillas', 20.80, 12.48, 11, TRUE),
  (1, 'PB029', 'Ciabatta grande', 22.40, 13.44, 21, TRUE),
  (1, 'PB030', 'Ciabatta mini', 9.60, 5.76, 29, TRUE),
  (1, 'PB031', 'Pan para hamburguesa', 9.00, 5.40, 11, TRUE),
  (1, 'PB032', 'Pan para hamburguesa integral', 10.80, 6.48, 37, TRUE),
  (1, 'PB033', 'Pan para hamburguesa con semillas', 11.70, 7.02, 10, TRUE),
  (1, 'PB034', 'Pan para hamburguesa grande', 12.60, 7.56, 22, TRUE),
  (1, 'PB035', 'Pan para hamburguesa mini', 5.40, 3.24, 14, TRUE),
  (1, 'PB036', 'Pan para hot dog', 8.00, 4.80, 9, TRUE),
  (1, 'PB037', 'Pan para hot dog integral', 9.60, 5.76, 14, TRUE),
  (1, 'PB038', 'Pan para hot dog con semillas', 10.40, 6.24, 26, TRUE),
  (1, 'PB039', 'Pan para hot dog grande', 11.20, 6.72, 8, TRUE),
  (1, 'PB040', 'Pan para hot dog mini', 4.80, 2.88, 37, TRUE),
  (2, 'PD001', 'Concha', 12.00, 7.20, 6, TRUE),
  (2, 'PD002', 'Concha de vainilla', 12.60, 7.56, 6, TRUE),
  (2, 'PD003', 'Concha de chocolate', 13.20, 7.92, 15, TRUE),
  (2, 'PD004', 'Concha de fresa', 12.60, 7.56, 34, TRUE),
  (2, 'PD005', 'Concha de nuez', 14.40, 8.64, 36, TRUE),
  (2, 'PD006', 'Concha de crema', 13.80, 8.28, 29, TRUE),
  (2, 'PD007', 'Cuernito', 12.00, 7.20, 22, TRUE),
  (2, 'PD008', 'Cuernito de vainilla', 12.60, 7.56, 32, TRUE),
  (2, 'PD009', 'Cuernito de chocolate', 13.20, 7.92, 31, TRUE),
  (2, 'PD010', 'Cuernito de fresa', 12.60, 7.56, 25, TRUE);

INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, costo_unitario, stock_minimo, activo) VALUES
  (2, 'PD011', 'Cuernito de nuez', 14.40, 8.64, 21, TRUE),
  (2, 'PD012', 'Cuernito de crema', 13.80, 8.28, 18, TRUE),
  (2, 'PD013', 'Oreja', 14.00, 8.40, 14, TRUE),
  (2, 'PD014', 'Oreja de vainilla', 14.70, 8.82, 18, TRUE),
  (2, 'PD015', 'Oreja de chocolate', 15.40, 9.24, 7, TRUE),
  (2, 'PD016', 'Oreja de fresa', 14.70, 8.82, 21, TRUE),
  (2, 'PD017', 'Oreja de nuez', 16.80, 10.08, 36, TRUE),
  (2, 'PD018', 'Oreja de crema', 16.10, 9.66, 34, TRUE),
  (2, 'PD019', 'Dona', 15.00, 9.00, 24, TRUE),
  (2, 'PD020', 'Dona de vainilla', 15.75, 9.45, 31, TRUE),
  (2, 'PD021', 'Dona de chocolate', 16.50, 9.90, 20, TRUE),
  (2, 'PD022', 'Dona de fresa', 15.75, 9.45, 7, TRUE),
  (2, 'PD023', 'Dona de nuez', 18.00, 10.80, 10, TRUE),
  (2, 'PD024', 'Dona de crema', 17.25, 10.35, 35, TRUE),
  (2, 'PD025', 'Mantecada', 10.00, 6.00, 29, TRUE),
  (2, 'PD026', 'Mantecada de vainilla', 10.50, 6.30, 13, TRUE),
  (2, 'PD027', 'Mantecada de chocolate', 11.00, 6.60, 24, TRUE),
  (2, 'PD028', 'Mantecada de fresa', 10.50, 6.30, 12, TRUE),
  (2, 'PD029', 'Mantecada de nuez', 12.00, 7.20, 33, TRUE),
  (2, 'PD030', 'Mantecada de crema', 11.50, 6.90, 29, TRUE),
  (2, 'PD031', 'Empanada', 15.00, 9.00, 5, TRUE),
  (2, 'PD032', 'Empanada de vainilla', 15.75, 9.45, 7, TRUE),
  (2, 'PD033', 'Empanada de chocolate', 16.50, 9.90, 22, TRUE),
  (2, 'PD034', 'Empanada de fresa', 15.75, 9.45, 24, TRUE),
  (2, 'PD035', 'Empanada de nuez', 18.00, 10.80, 24, TRUE),
  (2, 'PD036', 'Empanada de crema', 17.25, 10.35, 34, TRUE),
  (2, 'PD037', 'Polvorón', 8.00, 4.80, 31, TRUE),
  (2, 'PD038', 'Polvorón de vainilla', 8.40, 5.04, 6, TRUE),
  (2, 'PD039', 'Polvorón de chocolate', 8.80, 5.28, 8, TRUE),
  (2, 'PD040', 'Polvorón de fresa', 8.40, 5.04, 19, TRUE),
  (2, 'PD041', 'Polvorón de nuez', 9.60, 5.76, 32, TRUE),
  (2, 'PD042', 'Polvorón de crema', 9.20, 5.52, 6, TRUE),
  (2, 'PD043', 'Pan de elote', 22.00, 13.20, 6, TRUE),
  (2, 'PD044', 'Pan de elote de vainilla', 23.10, 13.86, 22, TRUE),
  (2, 'PD045', 'Pan de elote de chocolate', 24.20, 14.52, 31, TRUE),
  (2, 'PD046', 'Pan de elote de fresa', 23.10, 13.86, 20, TRUE),
  (2, 'PD047', 'Pan de elote de nuez', 26.40, 15.84, 27, TRUE),
  (2, 'PD048', 'Pan de elote de crema', 25.30, 15.18, 24, TRUE),
  (2, 'PD049', 'Rol de canela', 25.00, 15.00, 5, TRUE),
  (2, 'PD050', 'Rol de canela de vainilla', 26.25, 15.75, 32, TRUE),
  (2, 'PD051', 'Rol de canela de chocolate', 27.50, 16.50, 25, TRUE),
  (2, 'PD052', 'Rol de canela de fresa', 26.25, 15.75, 13, TRUE),
  (2, 'PD053', 'Rol de canela de nuez', 30.00, 18.00, 9, TRUE),
  (2, 'PD054', 'Rol de canela de crema', 28.75, 17.25, 34, TRUE),
  (2, 'PD055', 'Hojaldra', 14.00, 8.40, 6, TRUE),
  (2, 'PD056', 'Hojaldra de vainilla', 14.70, 8.82, 16, TRUE),
  (2, 'PD057', 'Hojaldra de chocolate', 15.40, 9.24, 20, TRUE),
  (2, 'PD058', 'Hojaldra de fresa', 14.70, 8.82, 10, TRUE),
  (2, 'PD059', 'Hojaldra de nuez', 16.80, 10.08, 18, TRUE),
  (2, 'PD060', 'Hojaldra de crema', 16.10, 9.66, 27, TRUE);

INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, costo_unitario, stock_minimo, activo) VALUES
  (2, 'PD061', 'Campechana', 16.00, 9.60, 27, TRUE),
  (2, 'PD062', 'Campechana de vainilla', 16.80, 10.08, 34, TRUE),
  (2, 'PD063', 'Campechana de chocolate', 17.60, 10.56, 7, TRUE),
  (2, 'PD064', 'Campechana de fresa', 16.80, 10.08, 13, TRUE),
  (2, 'PD065', 'Campechana de nuez', 19.20, 11.52, 31, TRUE),
  (2, 'PD066', 'Campechana de crema', 18.40, 11.04, 28, TRUE),
  (2, 'PD067', 'Banderilla', 13.00, 7.80, 37, TRUE),
  (2, 'PD068', 'Banderilla de vainilla', 13.65, 8.19, 20, TRUE),
  (2, 'PD069', 'Banderilla de chocolate', 14.30, 8.58, 11, TRUE),
  (2, 'PD070', 'Banderilla de fresa', 13.65, 8.19, 30, TRUE),
  (2, 'PD071', 'Banderilla de nuez', 15.60, 9.36, 37, TRUE),
  (2, 'PD072', 'Banderilla de crema', 14.95, 8.97, 20, TRUE),
  (2, 'PD073', 'Beso', 12.00, 7.20, 29, TRUE),
  (2, 'PD074', 'Beso de vainilla', 12.60, 7.56, 25, TRUE),
  (2, 'PD075', 'Beso de chocolate', 13.20, 7.92, 26, TRUE),
  (2, 'PD076', 'Beso de fresa', 12.60, 7.56, 17, TRUE),
  (2, 'PD077', 'Beso de nuez', 14.40, 8.64, 12, TRUE),
  (2, 'PD078', 'Beso de crema', 13.80, 8.28, 7, TRUE),
  (2, 'PD079', 'Moño', 11.00, 6.60, 13, TRUE),
  (2, 'PD080', 'Moño de vainilla', 11.55, 6.93, 12, TRUE),
  (2, 'PD081', 'Moño de chocolate', 12.10, 7.26, 17, TRUE),
  (2, 'PD082', 'Moño de fresa', 11.55, 6.93, 17, TRUE),
  (2, 'PD083', 'Moño de nuez', 13.20, 7.92, 5, TRUE),
  (2, 'PD084', 'Moño de crema', 12.65, 7.59, 33, TRUE),
  (3, 'RP001', 'Rebanada de pastel de chocolate', 38.50, 23.10, 14, TRUE),
  (3, 'RP002', 'Rebanada de pastel de vainilla', 35.00, 21.00, 19, TRUE),
  (3, 'RP003', 'Rebanada de pastel de fresa', 36.75, 22.05, 20, TRUE),
  (3, 'RP004', 'Rebanada de pastel de limón', 36.75, 22.05, 5, TRUE),
  (3, 'RP005', 'Rebanada de pastel de zarzamora', 40.25, 24.15, 11, TRUE),
  (3, 'RP006', 'Rebanada de pastel de nuez', 42.00, 25.20, 29, TRUE),
  (3, 'RP007', 'Gelatina de chocolate', 19.80, 11.88, 36, TRUE),
  (3, 'RP008', 'Gelatina de vainilla', 18.00, 10.80, 26, TRUE),
  (3, 'RP009', 'Gelatina de fresa', 18.90, 11.34, 22, TRUE),
  (3, 'RP010', 'Gelatina de limón', 18.90, 11.34, 10, TRUE),
  (3, 'RP011', 'Gelatina de zarzamora', 20.70, 12.42, 35, TRUE),
  (3, 'RP012', 'Gelatina de nuez', 21.60, 12.96, 5, TRUE),
  (3, 'RP013', 'Flan de chocolate', 27.50, 16.50, 31, TRUE),
  (3, 'RP014', 'Flan de vainilla', 25.00, 15.00, 27, TRUE),
  (3, 'RP015', 'Flan de fresa', 26.25, 15.75, 27, TRUE),
  (3, 'RP016', 'Flan de limón', 26.25, 15.75, 28, TRUE),
  (3, 'RP017', 'Flan de zarzamora', 28.75, 17.25, 27, TRUE),
  (3, 'RP018', 'Flan de nuez', 30.00, 18.00, 9, TRUE),
  (3, 'RP019', 'Pay de chocolate', 33.00, 19.80, 33, TRUE),
  (3, 'RP020', 'Pay de vainilla', 30.00, 18.00, 28, TRUE),
  (3, 'RP021', 'Pay de fresa', 31.50, 18.90, 6, TRUE),
  (3, 'RP022', 'Pay de limón', 31.50, 18.90, 14, TRUE),
  (3, 'RP023', 'Pay de zarzamora', 34.50, 20.70, 6, TRUE),
  (3, 'RP024', 'Pay de nuez', 36.00, 21.60, 15, TRUE),
  (3, 'RP025', 'Cheesecake de chocolate', 46.20, 27.72, 30, TRUE),
  (3, 'RP026', 'Cheesecake de vainilla', 42.00, 25.20, 12, TRUE);

INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, costo_unitario, stock_minimo, activo) VALUES
  (3, 'RP027', 'Cheesecake de fresa', 44.10, 26.46, 9, TRUE),
  (3, 'RP028', 'Cheesecake de limón', 44.10, 26.46, 24, TRUE),
  (3, 'RP029', 'Cheesecake de zarzamora', 48.30, 28.98, 5, TRUE),
  (3, 'RP030', 'Cheesecake de nuez', 50.40, 30.24, 9, TRUE),
  (3, 'RP031', 'Pastel tres leches de chocolate', 41.80, 25.08, 5, TRUE),
  (3, 'RP032', 'Pastel tres leches de vainilla', 38.00, 22.80, 12, TRUE),
  (3, 'RP033', 'Pastel tres leches de fresa', 39.90, 23.94, 36, TRUE),
  (3, 'RP034', 'Pastel tres leches de limón', 39.90, 23.94, 8, TRUE),
  (3, 'RP035', 'Pastel tres leches de zarzamora', 43.70, 26.22, 25, TRUE),
  (3, 'RP036', 'Pastel tres leches de nuez', 45.60, 27.36, 5, TRUE),
  (3, 'RP037', 'Muffin de chocolate', 24.20, 14.52, 7, TRUE),
  (3, 'RP038', 'Muffin de vainilla', 22.00, 13.20, 15, TRUE),
  (3, 'RP039', 'Muffin de fresa', 23.10, 13.86, 26, TRUE),
  (3, 'RP040', 'Muffin de limón', 23.10, 13.86, 12, TRUE),
  (3, 'RP041', 'Muffin de zarzamora', 25.30, 15.18, 18, TRUE),
  (3, 'RP042', 'Muffin de nuez', 26.40, 15.84, 24, TRUE),
  (3, 'RP043', 'Brownie de chocolate', 26.40, 15.84, 25, TRUE),
  (3, 'RP044', 'Brownie de vainilla', 24.00, 14.40, 32, TRUE),
  (3, 'RP045', 'Brownie de fresa', 25.20, 15.12, 10, TRUE),
  (3, 'RP046', 'Brownie de limón', 25.20, 15.12, 9, TRUE),
  (3, 'RP047', 'Brownie de zarzamora', 27.60, 16.56, 33, TRUE),
  (3, 'RP048', 'Brownie de nuez', 28.80, 17.28, 32, TRUE),
  (3, 'RP049', 'Galleta artesanal de chocolate', 13.20, 7.92, 33, TRUE),
  (3, 'RP050', 'Galleta artesanal de vainilla', 12.00, 7.20, 33, TRUE),
  (3, 'RP051', 'Galleta artesanal de fresa', 12.60, 7.56, 22, TRUE),
  (3, 'RP052', 'Galleta artesanal de limón', 12.60, 7.56, 7, TRUE),
  (3, 'RP053', 'Galleta artesanal de zarzamora', 13.80, 8.28, 11, TRUE),
  (3, 'RP054', 'Galleta artesanal de nuez', 14.40, 8.64, 9, TRUE),
  (4, 'CP001', 'Leche chico', 17.60, 10.56, 24, TRUE),
  (4, 'CP002', 'Leche mediano', 22.00, 13.20, 19, TRUE),
  (4, 'CP003', 'Leche grande', 28.60, 17.16, 33, TRUE),
  (4, 'CP004', 'Leche familiar', 39.60, 23.76, 12, TRUE),
  (4, 'CP005', 'Café para llevar chico', 16.00, 9.60, 35, TRUE),
  (4, 'CP006', 'Café para llevar mediano', 20.00, 12.00, 5, TRUE),
  (4, 'CP007', 'Café para llevar grande', 26.00, 15.60, 15, TRUE),
  (4, 'CP008', 'Café para llevar familiar', 36.00, 21.60, 36, TRUE),
  (4, 'CP009', 'Refresco chico', 16.00, 9.60, 25, TRUE),
  (4, 'CP010', 'Refresco mediano', 20.00, 12.00, 11, TRUE),
  (4, 'CP011', 'Refresco grande', 26.00, 15.60, 37, TRUE),
  (4, 'CP012', 'Refresco familiar', 36.00, 21.60, 5, TRUE),
  (4, 'CP013', 'Jugo chico', 14.40, 8.64, 36, TRUE),
  (4, 'CP014', 'Jugo mediano', 18.00, 10.80, 21, TRUE),
  (4, 'CP015', 'Jugo grande', 23.40, 14.04, 8, TRUE),
  (4, 'CP016', 'Jugo familiar', 32.40, 19.44, 19, TRUE),
  (4, 'CP017', 'Agua embotellada chico', 9.60, 5.76, 35, TRUE),
  (4, 'CP018', 'Agua embotellada mediano', 12.00, 7.20, 25, TRUE),
  (4, 'CP019', 'Agua embotellada grande', 15.60, 9.36, 13, TRUE),
  (4, 'CP020', 'Agua embotellada familiar', 21.60, 12.96, 25, TRUE),
  (4, 'CP021', 'Té chico', 12.80, 7.68, 16, TRUE),
  (4, 'CP022', 'Té mediano', 16.00, 9.60, 36, TRUE);

INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, costo_unitario, stock_minimo, activo) VALUES
  (4, 'CP023', 'Té grande', 20.80, 12.48, 37, TRUE),
  (4, 'CP024', 'Té familiar', 28.80, 17.28, 34, TRUE),
  (4, 'CP025', 'Chocolate caliente chico', 19.20, 11.52, 23, TRUE),
  (4, 'CP026', 'Chocolate caliente mediano', 24.00, 14.40, 16, TRUE),
  (4, 'CP027', 'Chocolate caliente grande', 31.20, 18.72, 14, TRUE),
  (4, 'CP028', 'Chocolate caliente familiar', 43.20, 25.92, 17, TRUE),
  (4, 'CP029', 'Atole chico', 14.40, 8.64, 28, TRUE),
  (4, 'CP030', 'Atole mediano', 18.00, 10.80, 17, TRUE),
  (4, 'CP031', 'Atole grande', 23.40, 14.04, 15, TRUE),
  (4, 'CP032', 'Atole familiar', 32.40, 19.44, 35, TRUE),
  (2, 'TM001', 'Pan de muerto', 25.00, 15.00, 0, FALSE),
  (2, 'TM002', 'Pan de muerto relleno', 32.00, 19.20, 0, FALSE),
  (2, 'TM003', 'Pan de muerto mini', 12.00, 7.20, 0, FALSE),
  (2, 'TM004', 'Rosca de reyes chica', 120.00, 72.00, 0, FALSE),
  (2, 'TM005', 'Rosca de reyes mediana', 190.00, 114.00, 0, FALSE),
  (2, 'TM006', 'Rosca de reyes grande', 280.00, 168.00, 0, FALSE);

-- Existencias iniciales registradas como ajuste (el stock se calcula en v_stock_productos).
INSERT INTO movimientos_inventario (id_producto, id_usuario, tipo_movimiento, cantidad, observacion)
SELECT p.id_producto, u.id_usuario, 'AJUSTE', t.cantidad, 'Inventario inicial'
FROM (
  SELECT 'PB001' AS codigo, 92 AS cantidad
UNION ALL
  SELECT 'PB002' AS codigo, 48 AS cantidad
UNION ALL
  SELECT 'PB003' AS codigo, 111 AS cantidad
UNION ALL
  SELECT 'PB004' AS codigo, 22 AS cantidad
UNION ALL
  SELECT 'PB005' AS codigo, 28 AS cantidad
UNION ALL
  SELECT 'PB006' AS codigo, 147 AS cantidad
UNION ALL
  SELECT 'PB007' AS codigo, 34 AS cantidad
UNION ALL
  SELECT 'PB008' AS codigo, 103 AS cantidad
UNION ALL
  SELECT 'PB009' AS codigo, 24 AS cantidad
UNION ALL
  SELECT 'PB010' AS codigo, 139 AS cantidad
UNION ALL
  SELECT 'PB011' AS codigo, 64 AS cantidad
UNION ALL
  SELECT 'PB012' AS codigo, 19 AS cantidad
UNION ALL
  SELECT 'PB013' AS codigo, 32 AS cantidad
UNION ALL
  SELECT 'PB014' AS codigo, 121 AS cantidad
UNION ALL
  SELECT 'PB015' AS codigo, 117 AS cantidad
UNION ALL
  SELECT 'PB016' AS codigo, 27 AS cantidad
UNION ALL
  SELECT 'PB017' AS codigo, 71 AS cantidad
UNION ALL
  SELECT 'PB018' AS codigo, 33 AS cantidad
UNION ALL
  SELECT 'PB019' AS codigo, 118 AS cantidad
UNION ALL
  SELECT 'PB020' AS codigo, 25 AS cantidad
UNION ALL
  SELECT 'PB021' AS codigo, 41 AS cantidad
UNION ALL
  SELECT 'PB022' AS codigo, 67 AS cantidad
UNION ALL
  SELECT 'PB023' AS codigo, 25 AS cantidad
UNION ALL
  SELECT 'PB024' AS codigo, 111 AS cantidad
UNION ALL
  SELECT 'PB025' AS codigo, 22 AS cantidad
UNION ALL
  SELECT 'PB026' AS codigo, 66 AS cantidad
UNION ALL
  SELECT 'PB027' AS codigo, 21 AS cantidad
UNION ALL
  SELECT 'PB028' AS codigo, 44 AS cantidad
UNION ALL
  SELECT 'PB029' AS codigo, 84 AS cantidad
UNION ALL
  SELECT 'PB030' AS codigo, 117 AS cantidad
UNION ALL
  SELECT 'PB031' AS codigo, 46 AS cantidad
UNION ALL
  SELECT 'PB032' AS codigo, 148 AS cantidad
UNION ALL
  SELECT 'PB033' AS codigo, 40 AS cantidad
UNION ALL
  SELECT 'PB034' AS codigo, 88 AS cantidad
UNION ALL
  SELECT 'PB035' AS codigo, 56 AS cantidad
UNION ALL
  SELECT 'PB036' AS codigo, 36 AS cantidad
UNION ALL
  SELECT 'PB037' AS codigo, 58 AS cantidad
UNION ALL
  SELECT 'PB038' AS codigo, 105 AS cantidad
UNION ALL
  SELECT 'PB039' AS codigo, 34 AS cantidad
UNION ALL
  SELECT 'PB040' AS codigo, 150 AS cantidad
UNION ALL
  SELECT 'PD001' AS codigo, 26 AS cantidad
UNION ALL
  SELECT 'PD002' AS codigo, 25 AS cantidad
UNION ALL
  SELECT 'PD003' AS codigo, 62 AS cantidad
UNION ALL
  SELECT 'PD004' AS codigo, 137 AS cantidad
UNION ALL
  SELECT 'PD005' AS codigo, 146 AS cantidad
UNION ALL
  SELECT 'PD006' AS codigo, 119 AS cantidad
UNION ALL
  SELECT 'PD007' AS codigo, 90 AS cantidad
UNION ALL
  SELECT 'PD008' AS codigo, 129 AS cantidad
UNION ALL
  SELECT 'PD009' AS codigo, 126 AS cantidad
UNION ALL
  SELECT 'PD010' AS codigo, 102 AS cantidad
UNION ALL
  SELECT 'PD011' AS codigo, 86 AS cantidad
UNION ALL
  SELECT 'PD012' AS codigo, 73 AS cantidad
UNION ALL
  SELECT 'PD013' AS codigo, 56 AS cantidad
UNION ALL
  SELECT 'PD014' AS codigo, 72 AS cantidad
UNION ALL
  SELECT 'PD015' AS codigo, 30 AS cantidad
UNION ALL
  SELECT 'PD016' AS codigo, 86 AS cantidad
UNION ALL
  SELECT 'PD017' AS codigo, 144 AS cantidad
UNION ALL
  SELECT 'PD018' AS codigo, 136 AS cantidad
UNION ALL
  SELECT 'PD019' AS codigo, 97 AS cantidad
UNION ALL
  SELECT 'PD020' AS codigo, 124 AS cantidad
UNION ALL
  SELECT 'PD021' AS codigo, 83 AS cantidad
UNION ALL
  SELECT 'PD022' AS codigo, 28 AS cantidad
UNION ALL
  SELECT 'PD023' AS codigo, 40 AS cantidad
UNION ALL
  SELECT 'PD024' AS codigo, 141 AS cantidad
UNION ALL
  SELECT 'PD025' AS codigo, 117 AS cantidad
UNION ALL
  SELECT 'PD026' AS codigo, 52 AS cantidad
UNION ALL
  SELECT 'PD027' AS codigo, 97 AS cantidad
UNION ALL
  SELECT 'PD028' AS codigo, 48 AS cantidad
UNION ALL
  SELECT 'PD029' AS codigo, 135 AS cantidad
UNION ALL
  SELECT 'PD030' AS codigo, 117 AS cantidad
UNION ALL
  SELECT 'PD031' AS codigo, 20 AS cantidad
UNION ALL
  SELECT 'PD032' AS codigo, 29 AS cantidad
UNION ALL
  SELECT 'PD033' AS codigo, 90 AS cantidad
UNION ALL
  SELECT 'PD034' AS codigo, 97 AS cantidad
UNION ALL
  SELECT 'PD035' AS codigo, 99 AS cantidad
UNION ALL
  SELECT 'PD036' AS codigo, 137 AS cantidad
UNION ALL
  SELECT 'PD037' AS codigo, 126 AS cantidad
UNION ALL
  SELECT 'PD038' AS codigo, 27 AS cantidad
UNION ALL
  SELECT 'PD039' AS codigo, 33 AS cantidad
UNION ALL
  SELECT 'PD040' AS codigo, 79 AS cantidad
UNION ALL
  SELECT 'PD041' AS codigo, 131 AS cantidad
UNION ALL
  SELECT 'PD042' AS codigo, 26 AS cantidad
UNION ALL
  SELECT 'PD043' AS codigo, 25 AS cantidad
UNION ALL
  SELECT 'PD044' AS codigo, 89 AS cantidad
UNION ALL
  SELECT 'PD045' AS codigo, 124 AS cantidad
UNION ALL
  SELECT 'PD046' AS codigo, 82 AS cantidad
UNION ALL
  SELECT 'PD047' AS codigo, 108 AS cantidad
UNION ALL
  SELECT 'PD048' AS codigo, 98 AS cantidad
UNION ALL
  SELECT 'PD049' AS codigo, 15 AS cantidad
UNION ALL
  SELECT 'PD050' AS codigo, 128 AS cantidad
UNION ALL
  SELECT 'PD051' AS codigo, 100 AS cantidad
UNION ALL
  SELECT 'PD052' AS codigo, 53 AS cantidad
UNION ALL
  SELECT 'PD053' AS codigo, 39 AS cantidad
UNION ALL
  SELECT 'PD054' AS codigo, 136 AS cantidad
UNION ALL
  SELECT 'PD055' AS codigo, 25 AS cantidad
UNION ALL
  SELECT 'PD056' AS codigo, 65 AS cantidad
UNION ALL
  SELECT 'PD057' AS codigo, 83 AS cantidad
UNION ALL
  SELECT 'PD058' AS codigo, 43 AS cantidad
UNION ALL
  SELECT 'PD059' AS codigo, 73 AS cantidad
UNION ALL
  SELECT 'PD060' AS codigo, 111 AS cantidad
UNION ALL
  SELECT 'PD061' AS codigo, 110 AS cantidad
UNION ALL
  SELECT 'PD062' AS codigo, 137 AS cantidad
UNION ALL
  SELECT 'PD063' AS codigo, 30 AS cantidad
UNION ALL
  SELECT 'PD064' AS codigo, 52 AS cantidad
UNION ALL
  SELECT 'PD065' AS codigo, 124 AS cantidad
UNION ALL
  SELECT 'PD066' AS codigo, 112 AS cantidad
UNION ALL
  SELECT 'PD067' AS codigo, 150 AS cantidad
UNION ALL
  SELECT 'PD068' AS codigo, 81 AS cantidad
UNION ALL
  SELECT 'PD069' AS codigo, 45 AS cantidad
UNION ALL
  SELECT 'PD070' AS codigo, 120 AS cantidad
UNION ALL
  SELECT 'PD071' AS codigo, 150 AS cantidad
UNION ALL
  SELECT 'PD072' AS codigo, 81 AS cantidad
UNION ALL
  SELECT 'PD073' AS codigo, 116 AS cantidad
UNION ALL
  SELECT 'PD074' AS codigo, 101 AS cantidad
UNION ALL
  SELECT 'PD075' AS codigo, 107 AS cantidad
UNION ALL
  SELECT 'PD076' AS codigo, 69 AS cantidad
UNION ALL
  SELECT 'PD077' AS codigo, 48 AS cantidad
UNION ALL
  SELECT 'PD078' AS codigo, 31 AS cantidad
UNION ALL
  SELECT 'PD079' AS codigo, 55 AS cantidad
UNION ALL
  SELECT 'PD080' AS codigo, 48 AS cantidad
UNION ALL
  SELECT 'PD081' AS codigo, 69 AS cantidad
UNION ALL
  SELECT 'PD082' AS codigo, 69 AS cantidad
UNION ALL
  SELECT 'PD083' AS codigo, 13 AS cantidad
UNION ALL
  SELECT 'PD084' AS codigo, 134 AS cantidad
UNION ALL
  SELECT 'RP001' AS codigo, 56 AS cantidad
UNION ALL
  SELECT 'RP002' AS codigo, 77 AS cantidad
UNION ALL
  SELECT 'RP003' AS codigo, 82 AS cantidad
UNION ALL
  SELECT 'RP004' AS codigo, 11 AS cantidad
UNION ALL
  SELECT 'RP005' AS codigo, 47 AS cantidad
UNION ALL
  SELECT 'RP006' AS codigo, 117 AS cantidad
UNION ALL
  SELECT 'RP007' AS codigo, 146 AS cantidad
UNION ALL
  SELECT 'RP008' AS codigo, 104 AS cantidad
UNION ALL
  SELECT 'RP009' AS codigo, 91 AS cantidad
UNION ALL
  SELECT 'RP010' AS codigo, 42 AS cantidad
UNION ALL
  SELECT 'RP011' AS codigo, 141 AS cantidad
UNION ALL
  SELECT 'RP012' AS codigo, 23 AS cantidad
UNION ALL
  SELECT 'RP013' AS codigo, 126 AS cantidad
UNION ALL
  SELECT 'RP014' AS codigo, 110 AS cantidad
UNION ALL
  SELECT 'RP015' AS codigo, 111 AS cantidad
UNION ALL
  SELECT 'RP016' AS codigo, 112 AS cantidad
UNION ALL
  SELECT 'RP017' AS codigo, 110 AS cantidad
UNION ALL
  SELECT 'RP018' AS codigo, 36 AS cantidad
UNION ALL
  SELECT 'RP019' AS codigo, 133 AS cantidad
UNION ALL
  SELECT 'RP020' AS codigo, 112 AS cantidad
UNION ALL
  SELECT 'RP021' AS codigo, 25 AS cantidad
UNION ALL
  SELECT 'RP022' AS codigo, 58 AS cantidad
UNION ALL
  SELECT 'RP023' AS codigo, 27 AS cantidad
UNION ALL
  SELECT 'RP024' AS codigo, 63 AS cantidad
UNION ALL
  SELECT 'RP025' AS codigo, 122 AS cantidad
UNION ALL
  SELECT 'RP026' AS codigo, 51 AS cantidad
UNION ALL
  SELECT 'RP027' AS codigo, 38 AS cantidad
UNION ALL
  SELECT 'RP028' AS codigo, 97 AS cantidad
UNION ALL
  SELECT 'RP029' AS codigo, 23 AS cantidad
UNION ALL
  SELECT 'RP030' AS codigo, 36 AS cantidad
UNION ALL
  SELECT 'RP031' AS codigo, 10 AS cantidad
UNION ALL
  SELECT 'RP032' AS codigo, 48 AS cantidad
UNION ALL
  SELECT 'RP033' AS codigo, 147 AS cantidad
UNION ALL
  SELECT 'RP034' AS codigo, 35 AS cantidad
UNION ALL
  SELECT 'RP035' AS codigo, 103 AS cantidad
UNION ALL
  SELECT 'RP036' AS codigo, 16 AS cantidad
UNION ALL
  SELECT 'RP037' AS codigo, 28 AS cantidad
UNION ALL
  SELECT 'RP038' AS codigo, 63 AS cantidad
UNION ALL
  SELECT 'RP039' AS codigo, 106 AS cantidad
UNION ALL
  SELECT 'RP040' AS codigo, 48 AS cantidad
UNION ALL
  SELECT 'RP041' AS codigo, 74 AS cantidad
UNION ALL
  SELECT 'RP042' AS codigo, 98 AS cantidad
UNION ALL
  SELECT 'RP043' AS codigo, 103 AS cantidad
UNION ALL
  SELECT 'RP044' AS codigo, 131 AS cantidad
UNION ALL
  SELECT 'RP045' AS codigo, 41 AS cantidad
UNION ALL
  SELECT 'RP046' AS codigo, 39 AS cantidad
UNION ALL
  SELECT 'RP047' AS codigo, 134 AS cantidad
UNION ALL
  SELECT 'RP048' AS codigo, 129 AS cantidad
UNION ALL
  SELECT 'RP049' AS codigo, 132 AS cantidad
UNION ALL
  SELECT 'RP050' AS codigo, 133 AS cantidad
UNION ALL
  SELECT 'RP051' AS codigo, 89 AS cantidad
UNION ALL
  SELECT 'RP052' AS codigo, 31 AS cantidad
UNION ALL
  SELECT 'RP053' AS codigo, 46 AS cantidad
UNION ALL
  SELECT 'RP054' AS codigo, 36 AS cantidad
UNION ALL
  SELECT 'CP001' AS codigo, 97 AS cantidad
UNION ALL
  SELECT 'CP002' AS codigo, 77 AS cantidad
UNION ALL
  SELECT 'CP003' AS codigo, 132 AS cantidad
UNION ALL
  SELECT 'CP004' AS codigo, 51 AS cantidad
UNION ALL
  SELECT 'CP005' AS codigo, 142 AS cantidad
UNION ALL
  SELECT 'CP006' AS codigo, 15 AS cantidad
UNION ALL
  SELECT 'CP007' AS codigo, 62 AS cantidad
UNION ALL
  SELECT 'CP008' AS codigo, 145 AS cantidad
UNION ALL
  SELECT 'CP009' AS codigo, 102 AS cantidad
UNION ALL
  SELECT 'CP010' AS codigo, 47 AS cantidad
UNION ALL
  SELECT 'CP011' AS codigo, 149 AS cantidad
UNION ALL
  SELECT 'CP012' AS codigo, 16 AS cantidad
UNION ALL
  SELECT 'CP013' AS codigo, 145 AS cantidad
UNION ALL
  SELECT 'CP014' AS codigo, 86 AS cantidad
UNION ALL
  SELECT 'CP015' AS codigo, 33 AS cantidad
UNION ALL
  SELECT 'CP016' AS codigo, 76 AS cantidad
UNION ALL
  SELECT 'CP017' AS codigo, 142 AS cantidad
UNION ALL
  SELECT 'CP018' AS codigo, 103 AS cantidad
UNION ALL
  SELECT 'CP019' AS codigo, 52 AS cantidad
UNION ALL
  SELECT 'CP020' AS codigo, 101 AS cantidad
UNION ALL
  SELECT 'CP021' AS codigo, 67 AS cantidad
UNION ALL
  SELECT 'CP022' AS codigo, 146 AS cantidad
UNION ALL
  SELECT 'CP023' AS codigo, 148 AS cantidad
UNION ALL
  SELECT 'CP024' AS codigo, 138 AS cantidad
UNION ALL
  SELECT 'CP025' AS codigo, 94 AS cantidad
UNION ALL
  SELECT 'CP026' AS codigo, 67 AS cantidad
UNION ALL
  SELECT 'CP027' AS codigo, 59 AS cantidad
UNION ALL
  SELECT 'CP028' AS codigo, 71 AS cantidad
UNION ALL
  SELECT 'CP029' AS codigo, 112 AS cantidad
UNION ALL
  SELECT 'CP030' AS codigo, 68 AS cantidad
UNION ALL
  SELECT 'CP031' AS codigo, 61 AS cantidad
UNION ALL
  SELECT 'CP032' AS codigo, 142 AS cantidad
) t
JOIN productos p ON p.codigo = t.codigo
JOIN usuarios u ON u.usuario = 'sistema';
