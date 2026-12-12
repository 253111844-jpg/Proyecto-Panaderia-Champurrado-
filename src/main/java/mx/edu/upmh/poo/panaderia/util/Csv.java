package mx.edu.upmh.poo.panaderia.util;

import java.math.BigDecimal;
import java.util.List;

/** Arma texto CSV (coma, comillas dobles) con BOM para que Excel respete los acentos. */
public final class Csv {
    private Csv() { }

    public static String generar(List<String> encabezados, List<List<Object>> filas) {
        StringBuilder sb = new StringBuilder("﻿");
        linea(sb, List.copyOf(encabezados));
        for (List<Object> f : filas) {
            linea(sb, f);
        }
        return sb.toString();
    }

    private static void linea(StringBuilder sb, List<?> valores) {
        for (int i = 0; i < valores.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(celda(valores.get(i)));
        }
        sb.append("\r\n");
    }

    static String celda(Object v) {
        String t = v == null ? "" : v instanceof BigDecimal d ? Formatos.decimal(d) : v.toString();
        // Comillas si hay separadores; un signo = + - @ al inicio se neutraliza para que Excel no lo tome como fórmula.
        if (!t.isEmpty() && "=+-@".indexOf(t.charAt(0)) >= 0 && !(v instanceof Number)) {
            t = "'" + t;
        }
        if (t.contains(",") || t.contains("\"") || t.contains("\n") || t.contains("\r")) {
            t = "\"" + t.replace("\"", "\"\"") + "\"";
        }
        return t;
    }
}
