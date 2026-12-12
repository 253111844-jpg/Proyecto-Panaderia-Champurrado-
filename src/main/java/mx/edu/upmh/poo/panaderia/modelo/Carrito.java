package mx.edu.upmh.poo.panaderia.modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Carrito del punto de venta, guardado en la sesión. Un producto aparece una sola vez. */
public class Carrito implements Serializable {

    private final Map<Integer, LineaVenta> lineas = new LinkedHashMap<>();

    /** Suma la cantidad al renglón del producto; si el resultado es 0 o menos, lo quita. */
    public synchronized void agregar(Producto p, int cantidad) {
        LineaVenta actual = lineas.get(p.id());
        int nueva = (actual == null ? 0 : actual.cantidad()) + cantidad;
        if (nueva <= 0) {
            lineas.remove(p.id());
        } else {
            lineas.put(p.id(), new LineaVenta(p.id(), p.codigo(), p.nombre(), nueva, p.precio()));
        }
    }

    public synchronized void quitar(int idProducto) {
        lineas.remove(idProducto);
    }

    public synchronized void vaciar() {
        lineas.clear();
    }

    public synchronized List<LineaVenta> getLineas() {
        return List.copyOf(lineas.values());
    }

    public synchronized boolean isVacio() {
        return lineas.isEmpty();
    }

    public synchronized BigDecimal getTotal() {
        return lineas.values().stream().map(LineaVenta::subtotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public synchronized int getPiezas() {
        return lineas.values().stream().mapToInt(LineaVenta::cantidad).sum();
    }
}
