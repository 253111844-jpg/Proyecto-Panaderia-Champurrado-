package mx.edu.upmh.poo.panaderia.util;

import java.nio.file.Path;

/** Carpeta de archivos generados (recibos y Excel). Sale de PANADERIA_DIR; si falta, ~/panaderia. */
public final class Rutas {
    private Rutas() { }

    public static Path base() {
        String dir = System.getenv("PANADERIA_DIR");
        return (dir == null || dir.isBlank())
                ? Path.of(System.getProperty("user.home"), "panaderia")
                : Path.of(dir.trim());
    }

    public static Path recibos() {
        return base().resolve("recibos");
    }

    public static Path registroVentas() {
        return base().resolve("registro_ventas.xlsx");
    }
}
