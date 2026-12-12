package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.util.Formatos;
import mx.edu.upmh.poo.panaderia.util.Negocio;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Recibo de 36 columnas en UTF-8: PANADERIA_DIR/recibos/recibo_V-000123.txt */
public class ReciboTxt implements SalidaVenta {

    public static final int ANCHO = 36;
    private static final String RAYA = "-".repeat(ANCHO);
    private final Path carpeta;

    public ReciboTxt(Path carpeta) {
        this.carpeta = carpeta;
    }

    @Override
    public String nombre() {
        return "Recibo .txt";
    }

    @Override
    public void registrar(Venta venta) throws IOException {
        escribir(venta);
    }

    /** Al cancelar se reescribe el recibo con la marca de venta cancelada. */
    @Override
    public void cancelada(Venta venta) throws IOException {
        escribir(venta);
    }

    public Path archivo(Venta venta) {
        return carpeta.resolve("recibo_" + venta.folio() + ".txt");
    }

    private void escribir(Venta venta) throws IOException {
        Files.createDirectories(carpeta);
        Files.writeString(archivo(venta), texto(venta), StandardCharsets.UTF_8);
    }

    /** Texto del recibo; lo usan el archivo y la reimpresión en pantalla. */
    public static String texto(Venta v) {
        StringBuilder sb = new StringBuilder();
        sb.append(centro(Negocio.NOMBRE.toUpperCase())).append('\n');
        sb.append(centro(Negocio.LUGAR)).append('\n');
        sb.append(RAYA).append('\n');
        if (v.cancelada()) {
            sb.append(centro("*** VENTA CANCELADA ***")).append('\n');
        }
        sb.append("Folio: ").append(v.folio()).append('\n');
        sb.append("Fecha: ").append(v.fechaHoraTexto()).append('\n');
        sb.append(recortar("Atendió: " + v.cajero(), ANCHO)).append('\n');
        sb.append(RAYA).append('\n');
        sb.append(String.format("%-5s%-21s%10s%n", "Cant", "Producto", "Importe"));
        for (LineaVenta l : v.lineas()) {
            List<String> renglones = partir(l.nombre(), 21);
            sb.append(String.format("%4d %-21s%10s%n", l.cantidad(), renglones.get(0), Formatos.decimal(l.subtotal())));
            for (String resto : renglones.subList(1, renglones.size())) {
                sb.append("     ").append(resto).append('\n');
            }
            sb.append("     @ ").append(Formatos.dinero(l.precioUnitario())).append('\n');
        }
        sb.append(RAYA).append('\n');
        sb.append(par("TOTAL", v.total()));
        if (v.montoRecibido() != null) {
            sb.append(par("Efectivo", v.montoRecibido()));
            sb.append(par("Cambio", v.cambio()));
        }
        sb.append("Piezas: ").append(v.piezas()).append('\n');
        sb.append(RAYA).append('\n');
        sb.append(centro("Gracias por su compra")).append('\n');
        return sb.toString().replace("\r\n", "\n");
    }

    /** Parte un texto en renglones de máximo "ancho" caracteres, cortando en espacios cuando se puede. */
    static List<String> partir(String texto, int ancho) {
        List<String> renglones = new ArrayList<>();
        StringBuilder actual = new StringBuilder();
        for (String palabra : texto.trim().split("\\s+")) {
            while (palabra.length() > ancho) {           // palabra más larga que el renglón: se corta
                if (!actual.isEmpty()) {
                    renglones.add(actual.toString());
                    actual.setLength(0);
                }
                renglones.add(palabra.substring(0, ancho));
                palabra = palabra.substring(ancho);
            }
            if (actual.length() + (actual.isEmpty() ? 0 : 1) + palabra.length() > ancho) {
                renglones.add(actual.toString());
                actual.setLength(0);
            }
            if (!actual.isEmpty()) {
                actual.append(' ');
            }
            actual.append(palabra);
        }
        if (!actual.isEmpty() || renglones.isEmpty()) {
            renglones.add(actual.toString());
        }
        return renglones;
    }

    private static String par(String etiqueta, BigDecimal valor) {
        String monto = Formatos.dinero(valor);
        return etiqueta + " ".repeat(Math.max(1, ANCHO - etiqueta.length() - monto.length())) + monto + "\n";
    }

    private static String centro(String t) {
        t = recortar(t, ANCHO);
        return " ".repeat((ANCHO - t.length()) / 2) + t;
    }

    private static String recortar(String t, int max) {
        return t.length() <= max ? t : t.substring(0, max);
    }
}
