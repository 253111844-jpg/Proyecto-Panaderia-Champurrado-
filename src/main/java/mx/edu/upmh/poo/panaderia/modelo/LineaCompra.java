package mx.edu.upmh.poo.panaderia.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.math.RoundingMode;

public record LineaCompra(int idProducto, String codigo, String nombre, int cantidad, BigDecimal costoUnitario)
        implements Serializable {

    public BigDecimal subtotal() {
        return costoUnitario.multiply(BigDecimal.valueOf(cantidad)).setScale(2, RoundingMode.HALF_UP);
    }
}
