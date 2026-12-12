package mx.edu.upmh.poo.panaderia.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

/** Renglón de una venta. El precio es el vigente al cobrar; el subtotal se calcula, no se guarda. */
public record LineaVenta(int idProducto, String codigo, String nombre, int cantidad, BigDecimal precioUnitario)
        implements Serializable {

    public BigDecimal subtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }

    public LineaVenta conCantidad(int nueva) {
        return new LineaVenta(idProducto, codigo, nombre, nueva, precioUnitario);
    }
}
