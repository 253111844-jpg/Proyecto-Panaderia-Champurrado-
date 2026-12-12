package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.ConflictoException;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.dao.VentaDAO;
import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.modelo.VentaResumen;
import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class VentaDAOJdbc implements VentaDAO {

    /** Producto tal como está en la base en el momento de cobrar. */
    private record Fila(int id, String codigo, String nombre, BigDecimal precio, boolean activo) { }

    private static final String ENCABEZADO = "SELECT v.id_venta, v.fecha_hora, u.nombre_completo, v.estado, "
            + "v.monto_recibido FROM ventas v JOIN usuarios u ON u.id_usuario = v.id_usuario";

    private static final String DETALLE = "SELECT d.id_venta, d.id_producto, p.codigo, p.nombre, d.cantidad, "
            + "d.precio_unitario FROM detalle_ventas d JOIN productos p ON p.id_producto = d.id_producto";

    @Override
    public Map<Integer, Integer> existencias(Collection<Integer> ids) {
        if (ids.isEmpty()) {
            return Map.of();
        }
        Map<Integer, Integer> mapa = new HashMap<>();
        Sql.consultar("SELECT id_producto, stock_actual FROM v_stock_productos WHERE id_producto IN ("
                        + Sql.marcas(ids.size()) + ")",
                rs -> mapa.put(rs.getInt(1), rs.getInt(2)), ids.toArray());
        return mapa;
    }

    @Override
    public Venta registrar(int idUsuario, List<LineaVenta> lineas, BigDecimal montoRecibido)
            throws ConflictoException {
        // Cantidad por producto en el orden del carrito; los bloqueos se piden en orden de id (evita interbloqueos).
        Map<Integer, Integer> pedido = new LinkedHashMap<>();
        for (LineaVenta l : lineas) {
            pedido.merge(l.idProducto(), l.cantidad(), Integer::sum);
        }
        if (pedido.isEmpty()) {
            throw new ConflictoException("El carrito está vacío.");
        }
        Object[] ids = new TreeSet<>(pedido.keySet()).toArray();
        String in = Sql.marcas(ids.length);

        return Sql.transaccion(c -> {
            Map<Integer, Fila> filas = new HashMap<>();
            Sql.consultar(c, "SELECT id_producto, codigo, nombre, precio_unitario, activo FROM productos "
                            + "WHERE id_producto IN (" + in + ") ORDER BY id_producto FOR UPDATE",
                    rs -> filas.put(rs.getInt(1), new Fila(rs.getInt(1), rs.getString(2), rs.getString(3),
                            rs.getBigDecimal(4), rs.getBoolean(5))), ids);
            // Con las filas bloqueadas, la existencia ya incluye cualquier venta que haya terminado antes.
            Map<Integer, Integer> stock = new HashMap<>();
            Sql.consultar(c, "SELECT id_producto, stock_actual FROM v_stock_productos WHERE id_producto IN (" + in + ")",
                    rs -> stock.put(rs.getInt(1), rs.getInt(2)), ids);

            List<LineaVenta> definitivas = new ArrayList<>();
            for (Map.Entry<Integer, Integer> e : pedido.entrySet()) {
                Fila f = filas.get(e.getKey());
                if (f == null || !f.activo()) {
                    throw new ConflictoException("Un producto del carrito ya no está a la venta. Quítalo y vuelve a cobrar.");
                }
                int hay = stock.getOrDefault(f.id(), 0);
                if (hay < e.getValue()) {
                    throw new ConflictoException("No hay existencia suficiente de " + f.nombre() + ": hay " + hay
                            + " y se piden " + e.getValue() + ".");
                }
                definitivas.add(new LineaVenta(f.id(), f.codigo(), f.nombre(), e.getValue(), f.precio()));
            }
            BigDecimal total = definitivas.stream().map(LineaVenta::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            if (montoRecibido.compareTo(total) < 0) {
                throw new ConflictoException("El total cambió a " + Formatos.dinero(total)
                        + " y el efectivo recibido no alcanza.");
            }

            int idVenta = Sql.insertar(c, "INSERT INTO ventas (id_usuario, monto_recibido) VALUES (?, ?)",
                    idUsuario, montoRecibido);
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO detalle_ventas "
                    + "(id_venta, id_producto, cantidad, precio_unitario) VALUES (?, ?, ?, ?)")) {
                for (LineaVenta l : definitivas) {
                    ps.setInt(1, idVenta);
                    ps.setInt(2, l.idProducto());
                    ps.setInt(3, l.cantidad());
                    ps.setBigDecimal(4, l.precioUnitario());
                    ps.addBatch();
                }
                ps.executeBatch();
            }
            return leer(c, idVenta).orElseThrow(() -> new SQLException("No se pudo leer la venta recién guardada"));
        });
    }

    @Override
    public Optional<Venta> buscar(int idVenta) {
        try {
            return Sql.transaccion(c -> leer(c, idVenta));
        } catch (ConflictoException e) {
            throw new IllegalStateException(e);   // leer no produce conflictos
        }
    }

    private static Optional<Venta> leer(Connection c, int idVenta) throws SQLException {
        List<Venta> encabezados = Sql.consultar(c, ENCABEZADO + " WHERE v.id_venta = ?",
                rs -> venta(rs, new ArrayList<>()), idVenta);
        if (encabezados.isEmpty()) {
            return Optional.empty();
        }
        Venta v = encabezados.get(0);
        v.lineas().addAll(Sql.consultar(c, DETALLE + " WHERE d.id_venta = ? ORDER BY d.id_detalle_venta",
                VentaDAOJdbc::linea, idVenta));
        return Optional.of(new Venta(v.id(), v.fechaHora(), v.cajero(), v.estado(), v.montoRecibido(),
                List.copyOf(v.lineas())));
    }

    @Override
    public List<VentaResumen> listar(LocalDate desde, LocalDate hasta) {
        return Sql.consultar("SELECT t.id_venta, t.fecha_hora, u.nombre_completo, t.estado, t.total, "
                        + "COALESCE(SUM(d.cantidad), 0) FROM v_ventas_totales t "
                        + "JOIN usuarios u ON u.id_usuario = t.id_usuario "
                        + "LEFT JOIN detalle_ventas d ON d.id_venta = t.id_venta "
                        + "WHERE t.fecha_hora >= ? AND t.fecha_hora < ? "
                        + "GROUP BY t.id_venta, t.fecha_hora, u.nombre_completo, t.estado, t.total "
                        + "ORDER BY t.id_venta DESC",
                rs -> new VentaResumen(rs.getInt(1), rs.getObject(2, LocalDateTime.class), rs.getString(3),
                        rs.getString(4), rs.getBigDecimal(5), rs.getInt(6)),
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Venta> listarCompletas(LocalDate desde, LocalDate hasta) {
        Object[] rango = {desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay()};
        Map<Integer, List<LineaVenta>> detalle = new HashMap<>();
        Sql.consultar(DETALLE + " JOIN ventas v ON v.id_venta = d.id_venta "
                        + "WHERE v.fecha_hora >= ? AND v.fecha_hora < ? ORDER BY d.id_venta, d.id_detalle_venta",
                rs -> detalle.computeIfAbsent(rs.getInt(1), k -> new ArrayList<>()).add(linea(rs)), rango);
        return Sql.consultar(ENCABEZADO + " WHERE v.fecha_hora >= ? AND v.fecha_hora < ? ORDER BY v.id_venta",
                rs -> venta(rs, List.copyOf(detalle.getOrDefault(rs.getInt(1), List.of()))), rango);
    }

    @Override
    public boolean cancelar(int idVenta) {
        return Sql.actualizar("UPDATE ventas SET estado = 'CANCELADA' WHERE id_venta = ? AND estado = 'COMPLETADA'",
                idVenta) == 1;
    }

    private static Venta venta(ResultSet rs, List<LineaVenta> lineas) throws SQLException {
        return new Venta(rs.getInt(1), rs.getObject(2, LocalDateTime.class), rs.getString(3), rs.getString(4),
                rs.getBigDecimal(5), lineas);
    }

    private static LineaVenta linea(ResultSet rs) throws SQLException {
        return new LineaVenta(rs.getInt(2), rs.getString(3), rs.getString(4), rs.getInt(5), rs.getBigDecimal(6));
    }
}
