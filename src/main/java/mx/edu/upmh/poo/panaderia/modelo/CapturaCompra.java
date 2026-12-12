package mx.edu.upmh.poo.panaderia.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Compra en captura, guardada en la sesión hasta que se registra. Un producto por renglón. */
public class CapturaCompra implements Serializable {

    private final Map<Integer, LineaCompra> lineas = new LinkedHashMap<>();

    /** Si el producto ya estaba, suma la cantidad y toma el último costo capturado. */
    public synchronized void agregar(LineaCompra nueva) {
        LineaCompra actual = lineas.get(nueva.idProducto());
        int cantidad = nueva.cantidad() + (actual == null ? 0 : actual.cantidad());
        lineas.put(nueva.idProducto(), new LineaCompra(nueva.idProducto(), nueva.codigo(), nueva.nombre(),
                cantidad, nueva.costoUnitario()));
    }

    public synchronized void quitar(int idProducto) {
        lineas.remove(idProducto);
    }

    public synchronized void vaciar() {
        lineas.clear();
    }

    public synchronized List<LineaCompra> getLineas() {
        return List.copyOf(lineas.values());
    }

    public synchronized boolean isVacia() {
        return lineas.isEmpty();
    }

    public synchronized BigDecimal getTotal() {
        return lineas.values().stream().map(LineaCompra::subtotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }
}
