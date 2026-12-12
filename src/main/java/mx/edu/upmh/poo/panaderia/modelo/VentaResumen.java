package mx.edu.upmh.poo.panaderia.modelo;

import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Una fila del historial de ventas (total y piezas vienen de v_ventas_totales y del detalle). */
public record VentaResumen(int id, LocalDateTime fechaHora, String cajero, String estado, BigDecimal total, int piezas) {

    public String folio() {
        return Venta.folio(id);
    }

    public boolean cancelada() {
        return Venta.CANCELADA.equals(estado);
    }

    public String fechaHoraTexto() {
        return Formatos.fechaHora(fechaHora);
    }
}
