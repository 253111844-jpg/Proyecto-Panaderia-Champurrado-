package mx.edu.upmh.poo.panaderia.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/** Formatos únicos del sistema: año de cuatro dígitos e importes con dos decimales. */
public final class Formatos {
    private Formatos() { }

    public static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    public static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static String fecha(LocalDate f) {
        return f == null ? "" : FECHA.format(f);
    }

    public static String fechaHora(LocalDateTime f) {
        return f == null ? "" : FECHA_HORA.format(f);
    }

    /** $1,234.50 */
    public static String dinero(BigDecimal v) {
        return v == null ? "" : "$" + String.format(Locale.US, "%,.2f", v.setScale(2, RoundingMode.HALF_UP));
    }

    /** 1234.50, para CSV y Excel. */
    public static String decimal(BigDecimal v) {
        return v == null ? "" : v.setScale(2, RoundingMode.HALF_UP).toPlainString();
    }
}
