"""Genera src/main/resources/db/datos-demo.sql con más de 200 artículos de ejemplo.
Precios, costos y existencias son ficticios. Uso: python3 tools/generar_datos_demo.py"""
import random
random.seed(7)

# (id_categoria, prefijo, [(base, precio)], [(variante, factor)])
catalogo = [
 (1, "PB", [("Bolillo", 3), ("Telera", 3.5), ("Baguette", 18), ("Birote", 4), ("Pan de caja", 38),
            ("Ciabatta", 16), ("Pan para hamburguesa", 9), ("Pan para hot dog", 8)],
           [("", 1), (" integral", 1.2), (" con semillas", 1.3), (" grande", 1.4), (" mini", .6)]),
 (2, "PD", [("Concha", 12), ("Cuernito", 12), ("Oreja", 14), ("Dona", 15), ("Mantecada", 10), ("Empanada", 15),
            ("Polvorón", 8), ("Pan de elote", 22), ("Rol de canela", 25), ("Hojaldra", 14),
            ("Campechana", 16), ("Banderilla", 13), ("Beso", 12), ("Moño", 11)],
           [("", 1), (" de vainilla", 1.05), (" de chocolate", 1.1), (" de fresa", 1.05), (" de nuez", 1.2), (" de crema", 1.15)]),
 (3, "RP", [("Rebanada de pastel", 35), ("Gelatina", 18), ("Flan", 25), ("Pay", 30), ("Cheesecake", 42),
            ("Pastel tres leches", 38), ("Muffin", 22), ("Brownie", 24), ("Galleta artesanal", 12)],
           [(" de chocolate", 1.1), (" de vainilla", 1), (" de fresa", 1.05), (" de limón", 1.05), (" de zarzamora", 1.15), (" de nuez", 1.2)]),
 (4, "CP", [("Leche", 22), ("Café para llevar", 20), ("Refresco", 20), ("Jugo", 18),
            ("Agua embotellada", 12), ("Té", 16), ("Chocolate caliente", 24), ("Atole", 18)],
           [(" chico", .8), (" mediano", 1), (" grande", 1.3), (" familiar", 1.8)]),
]

productos = []
for cat, pref, bases, variantes in catalogo:
    n = 1
    for base, precio in bases:
        for var, factor in variantes:
            productos.append((cat, f"{pref}{n:03d}", base + var, round(precio * factor, 2), True))
            n += 1

# Productos de temporada, inactivos fuera de octubre-noviembre y enero
for n, nombre in enumerate(["Pan de muerto", "Pan de muerto relleno", "Pan de muerto mini",
                            "Rosca de reyes chica", "Rosca de reyes mediana", "Rosca de reyes grande"], 1):
    productos.append((2, f"TM{n:03d}", nombre, [25, 32, 12, 120, 190, 280][n - 1], False))

assert len(productos) >= 200
assert len({p[1] for p in productos}) == len(productos), "códigos repetidos"
assert len({p[2] for p in productos}) == len(productos), "nombres repetidos"

existencias = {}

def fila(p):
    cat, cod, nom, precio, activo = p
    stock = random.randint(10, 150) if activo else 0
    existencias[cod] = stock
    minimo = max(5, stock // 4) if activo else 0
    costo = round(precio * 0.6, 2)
    return f"  ({cat}, '{cod}', '{nom}', {precio:.2f}, {costo:.2f}, {minimo}, {'TRUE' if activo else 'FALSE'})"

sql = ["-- Datos de ejemplo para pruebas. Precios, costos, existencias y proveedores son ficticios:",
       "-- reemplazar por los reales del negocio. Generado por tools/generar_datos_demo.py.",
       "-- Ejecutar después de schema.sql, conectado a la misma base.", "",
       "-- Fuerza UTF-8 en esta conexión: sin esto, un cliente en latin1 guarda \"CafÃ©\" en lugar de \"Café\".",
       "SET NAMES utf8mb4;", "",
       "INSERT INTO proveedores (nombre, telefono) VALUES",
       "  ('Harinera local', NULL), ('Lácteos y huevo', NULL), ('Abarrotes mayoreo', NULL),",
       "  ('Bebidas y refrescos', NULL), ('Empaques y desechables', NULL), ('Insumos de repostería', NULL);", "",
       "-- Usuario inactivo que solo figura como autor de la carga inicial. No puede iniciar sesión.",
       "INSERT INTO usuarios (nombre_completo, usuario, contrasena_hash, rol, activo)",
       "VALUES ('Carga inicial', 'sistema', '!', 'ADMIN', FALSE);", ""]
for i in range(0, len(productos), 50):
    sql.append("INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, costo_unitario, stock_minimo, activo) VALUES")
    sql.append(",\n".join(fila(p) for p in productos[i:i + 50]) + ";\n")

# El stock no se guarda: las existencias iniciales entran como movimientos de ajuste.
inicial = [(c, q) for c, q in existencias.items() if q > 0]
sql.append("-- Existencias iniciales registradas como ajuste (el stock se calcula en v_stock_productos).")
sql.append("INSERT INTO movimientos_inventario (id_producto, id_usuario, tipo_movimiento, cantidad, observacion)")
sql.append("SELECT p.id_producto, u.id_usuario, 'AJUSTE', t.cantidad, 'Inventario inicial'")
sql.append("FROM (")
sql.append("\nUNION ALL\n".join(f"  SELECT '{c}' AS codigo, {q} AS cantidad" for c, q in inicial))
sql.append(") t")
sql.append("JOIN productos p ON p.codigo = t.codigo")
sql.append("JOIN usuarios u ON u.usuario = 'sistema';")
open("src/main/resources/db/datos-demo.sql", "w", encoding="utf-8").write("\n".join(sql) + "\n")
print(len(productos), "productos y", len(inicial), "existencias iniciales generados")
