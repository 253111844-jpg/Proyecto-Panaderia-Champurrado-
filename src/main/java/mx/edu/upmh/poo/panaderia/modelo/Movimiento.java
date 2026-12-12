package mx.edu.upmh.poo.panaderia.modelo;

import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.time.LocalDateTime;

public record Movimiento(int id, LocalDateTime fechaHora, String codigo, String producto, TipoMovimiento tipo,
                         int cantidad, String usuario, String observacion) {

    /** Lo que suma o resta a la existencia. */
    public int efecto() {
        return tipo == TipoMovimiento.MERMA ? -cantidad : cantidad;
    }

    public String fechaHoraTexto() {
        return Formatos.fechaHora(fechaHora);
    }
}
