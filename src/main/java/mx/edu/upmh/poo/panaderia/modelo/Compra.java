package mx.edu.upmh.poo.panaderia.modelo;

import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Compra para el listado; el total sale de v_compras_totales. */
public record Compra(int id, String proveedor, String folio, LocalDateTime fechaHora, String estado,
                     String usuario, BigDecimal total) {

    public static final String RECIBIDA = "RECIBIDA";
    public static final String CANCELADA = "CANCELADA";

    public boolean cancelada() {
        return CANCELADA.equals(estado);
    }

    public String fechaHoraTexto() {
        return Formatos.fechaHora(fechaHora);
    }
}
