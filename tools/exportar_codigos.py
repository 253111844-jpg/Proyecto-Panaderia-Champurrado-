"""Junta el código del proyecto en un solo .txt para revisarlo o compartirlo.
Uso, desde la raíz del proyecto: python tools/exportar_codigos.py
Nunca incluye archivos con credenciales (db.properties, .env)."""
import os

# La raíz es la carpeta que contiene a tools/, no la carpeta del script.
RAIZ = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SALIDA = os.path.join(RAIZ, "todos_los_codigos.txt")

EXTENSIONES = {".java", ".xml", ".properties", ".sql", ".html", ".js", ".css",
               ".py", ".jsp", ".jspf", ".mermaid", ".md"}
IGNORAR_CARPETAS = {".git", ".idea", "target", "build", "out", "node_modules",
                    "venv", ".venv", "__pycache__"}
# Archivos con contraseñas: jamás se exportan aunque su extensión esté permitida.
IGNORAR_ARCHIVOS = {"db.properties", ".env", "todos_los_codigos.txt"}

archivos = []
for carpeta, subcarpetas, nombres in os.walk(RAIZ):
    subcarpetas[:] = [d for d in subcarpetas if d not in IGNORAR_CARPETAS]
    for nombre in nombres:
        if nombre in IGNORAR_ARCHIVOS:
            continue
        if os.path.splitext(nombre)[1].lower() in EXTENSIONES:
            archivos.append(os.path.join(carpeta, nombre))

archivos.sort()

with open(SALIDA, "w", encoding="utf-8") as out:
    for ruta in archivos:
        out.write(f"\n===== {os.path.relpath(ruta, RAIZ)} =====\n")
        try:
            with open(ruta, "r", encoding="utf-8", errors="replace") as f:
                out.write(f.read())
        except OSError as e:
            out.write(f"[No se pudo leer: {e}]")
        out.write("\n")

print(f"Archivos exportados: {len(archivos)}")
print(f"Resultado en: {SALIDA}")
