package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.modelo.VentaResumen;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface VentaDAO {
    /** Existencia actual (v_stock_productos) de cada producto pedido. */
    Map<Integer, Integer> existencias(Collection<Integer> idsProducto);

    /**
     * Guarda la venta en una transacción: bloquea los productos (FOR UPDATE), relee precio y existencia
     * de la base, valida y después inserta ventas y detalle_ventas. Las líneas solo aportan id y cantidad.
     */
    Venta registrar(int idUsuario, List<LineaVenta> lineas, BigDecimal montoRecibido) throws ConflictoException;

    Optional<Venta> buscar(int idVenta);

    /** Ventas con fecha entre desde y hasta (incluidos), más recientes primero. */
    List<VentaResumen> listar(LocalDate desde, LocalDate hasta);

    /** Ventas completas (con detalle) del periodo, para el Excel a demanda. */
    List<Venta> listarCompletas(LocalDate desde, LocalDate hasta);

    /** Pasa a CANCELADA una venta COMPLETADA. Devuelve false si no existía o ya estaba cancelada. */
    boolean cancelar(int idVenta);
}
