package mx.edu.upmh.poo.panaderia.modelo;

import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Venta con su detalle. Total, cambio, piezas y folio son derivados: no existen como columnas. */
public record Venta(int id, LocalDateTime fechaHora, String cajero, String estado,
                    BigDecimal montoRecibido, List<LineaVenta> lineas) {

    public static final String COMPLETADA = "COMPLETADA";
    public static final String CANCELADA = "CANCELADA";

    /** Folio visible: V-000123. Es el id_venta con formato. */
    public static String folio(int id) {
        return String.format("V-%06d", id);
    }

    public String folio() {
        return folio(id);
    }

    public BigDecimal total() {
        return lineas.stream().map(LineaVenta::subtotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    /** null si la venta es anterior a la columna monto_recibido. */
    public BigDecimal cambio() {
        return montoRecibido == null ? null : montoRecibido.subtract(total());
    }

    public int piezas() {
        return lineas.stream().mapToInt(LineaVenta::cantidad).sum();
    }

    public boolean cancelada() {
        return CANCELADA.equals(estado);
    }

    public String fechaHoraTexto() {
        return Formatos.fechaHora(fechaHora);
    }
}
