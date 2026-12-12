package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.ConflictoException;
import mx.edu.upmh.poo.panaderia.dao.VentaDAO;
import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.ResultadoVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.modelo.VentaResumen;
import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Cobro, consulta y cancelación de ventas. Recibe el DAO por interfaz para probarlo con un DAO falso. */
public class VentaService {

    private final VentaDAO dao;
    private final List<SalidaVenta> salidas;

    public VentaService(VentaDAO dao, List<SalidaVenta> salidas) {
        this.dao = dao;
        this.salidas = List.copyOf(salidas);
    }

    /**
     * Valida y guarda la venta; después ejecuta cada salida. Se bloquea si el carrito está vacío,
     * si el efectivo es menor al total o si falta existencia.
     */
    public ResultadoVenta cobrar(int idUsuario, List<LineaVenta> carrito, BigDecimal montoRecibido)
            throws VentaException {
        if (carrito == null || carrito.isEmpty()) {
            throw new VentaException("El carrito está vacío.");
        }
        if (montoRecibido == null || montoRecibido.signum() < 0) {
            throw new VentaException("Captura el efectivo recibido.");
        }
        if (montoRecibido.stripTrailingZeros().scale() > 2) {
            throw new VentaException("El efectivo admite máximo dos decimales.");
        }
        Map<Integer, Integer> pedido = new LinkedHashMap<>();
        Map<Integer, String> nombres = new HashMap<>();
        for (LineaVenta l : carrito) {
            if (l.cantidad() <= 0) {
                throw new VentaException("La cantidad de " + l.nombre() + " debe ser mayor a cero.");
            }
            pedido.merge(l.idProducto(), l.cantidad(), Integer::sum);
            nombres.put(l.idProducto(), l.nombre());
        }
        BigDecimal total = total(carrito);
        if (montoRecibido.compareTo(total) < 0) {
            throw new VentaException("El efectivo (" + Formatos.dinero(montoRecibido)
                    + ") es menor al total (" + Formatos.dinero(total) + ").");
        }
        Map<Integer, Integer> existencias = dao.existencias(pedido.keySet());
        for (Map.Entry<Integer, Integer> e : pedido.entrySet()) {
            int hay = existencias.getOrDefault(e.getKey(), 0);
            if (hay < e.getValue()) {
                throw new VentaException("No hay existencia suficiente de " + nombres.get(e.getKey())
                        + ": hay " + hay + " y se piden " + e.getValue() + ".");
            }
        }

        Venta venta;
        try {
            // El DAO vuelve a validar con las filas bloqueadas: otra caja pudo vender lo mismo en este instante.
            venta = dao.registrar(idUsuario, carrito, montoRecibido.setScale(2));
        } catch (ConflictoException e) {
            throw new VentaException(e.getMessage());
        }
        return new ResultadoVenta(venta, ejecutarSalidas(venta, false));
    }

    public static BigDecimal total(List<LineaVenta> lineas) {
        return lineas.stream().map(LineaVenta::subtotal).reduce(BigDecimal.ZERO.setScale(2), BigDecimal::add);
    }

    public Optional<Venta> buscar(int idVenta) {
        return dao.buscar(idVenta);
    }

    public List<VentaResumen> listar(LocalDate desde, LocalDate hasta) {
        return dao.listar(desde, hasta);
    }

    public List<Venta> listarCompletas(LocalDate desde, LocalDate hasta) {
        return dao.listarCompletas(desde, hasta);
    }

    /** Cancela una venta COMPLETADA: su mercancía vuelve a la existencia porque la vista ya no la resta. */
    public List<String> cancelar(int idVenta) throws VentaException {
        Venta v = dao.buscar(idVenta).orElseThrow(() -> new VentaException("La venta no existe."));
        if (v.cancelada()) {
            throw new VentaException("La venta " + v.folio() + " ya estaba cancelada.");
        }
        if (!dao.cancelar(idVenta)) {
            throw new VentaException("No se pudo cancelar la venta " + v.folio() + ".");
        }
        Venta cancelada = dao.buscar(idVenta).orElse(v);
        return ejecutarSalidas(cancelada, true);
    }

    private List<String> ejecutarSalidas(Venta venta, boolean cancelacion) {
        List<String> avisos = new ArrayList<>();
        for (SalidaVenta s : salidas) {
            try {
                if (cancelacion) {
                    s.cancelada(venta);
                } else {
                    s.registrar(venta);
                }
            } catch (IOException | RuntimeException e) {
                avisos.add(s.nombre() + ": " + e.getMessage());
            }
        }
        return List.copyOf(avisos);
    }
}
