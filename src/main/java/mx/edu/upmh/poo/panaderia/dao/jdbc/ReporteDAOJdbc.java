package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.ReporteDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Reportes;

import java.time.LocalDate;
import java.util.List;

public class ReporteDAOJdbc implements ReporteDAO {

    @Override
    public List<Reportes.Corte> corte(LocalDate desde, LocalDate hasta) {
        return Sql.consultar("SELECT c.fecha, u.nombre_completo, c.num_ventas, c.total_vendido, c.piezas_vendidas "
                        + "FROM v_corte_diario c JOIN usuarios u ON u.id_usuario = c.id_usuario "
                        + "WHERE c.fecha BETWEEN ? AND ? ORDER BY c.fecha, u.nombre_completo",
                rs -> new Reportes.Corte(rs.getObject(1, LocalDate.class), rs.getString(2), rs.getInt(3),
                        rs.getBigDecimal(4), rs.getInt(5)),
                desde, hasta);
    }

    @Override
    public List<Reportes.MasVendido> masVendidos(LocalDate desde, LocalDate hasta, int limite) {
        // Misma regla que v_mas_vendidos (solo ventas COMPLETADA), con filtro por fecha.
        return Sql.consultar("SELECT p.codigo, p.nombre, SUM(dv.cantidad) AS piezas, "
                        + "SUM(dv.cantidad * dv.precio_unitario) AS importe FROM detalle_ventas dv "
                        + "JOIN ventas v ON v.id_venta = dv.id_venta AND v.estado = 'COMPLETADA' "
                        + "JOIN productos p ON p.id_producto = dv.id_producto "
                        + "WHERE v.fecha_hora >= ? AND v.fecha_hora < ? "
                        + "GROUP BY p.id_producto, p.codigo, p.nombre ORDER BY piezas DESC, importe DESC LIMIT ?",
                rs -> new Reportes.MasVendido(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4)),
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay(), limite);
    }

    @Override
    public List<Reportes.StockBajo> stockBajo() {
        return Sql.consultar("SELECT codigo, nombre, stock_actual, stock_minimo FROM v_stock_bajo "
                        + "ORDER BY stock_actual - stock_minimo, nombre",
                rs -> new Reportes.StockBajo(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getInt(4)));
    }

    @Override
    public List<Reportes.CompraProveedor> comprasPorProveedor(LocalDate desde, LocalDate hasta) {
        // Misma regla que v_compras_proveedor (solo compras RECIBIDA), con filtro por fecha.
        return Sql.consultar("SELECT pr.nombre, COUNT(DISTINCT c.id_compra), "
                        + "COALESCE(SUM(dc.cantidad * dc.costo_unitario), 0) AS total FROM proveedores pr "
                        + "LEFT JOIN compras c ON c.id_proveedor = pr.id_proveedor AND c.estado = 'RECIBIDA' "
                        + "AND c.fecha_hora >= ? AND c.fecha_hora < ? "
                        + "LEFT JOIN detalle_compras dc ON dc.id_compra = c.id_compra "
                        + "GROUP BY pr.id_proveedor, pr.nombre ORDER BY total DESC, pr.nombre",
                rs -> new Reportes.CompraProveedor(rs.getString(1), rs.getInt(2), rs.getBigDecimal(3)),
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Override
    public List<Reportes.Inventario> inventarioValorizado() {
        return Sql.consultar("SELECT codigo, nombre, stock_actual, costo_unitario, valor_costo "
                        + "FROM v_inventario_valorizado ORDER BY valor_costo DESC, nombre",
                rs -> new Reportes.Inventario(rs.getString(1), rs.getString(2), rs.getInt(3), rs.getBigDecimal(4),
                        rs.getBigDecimal(5)));
    }
}
