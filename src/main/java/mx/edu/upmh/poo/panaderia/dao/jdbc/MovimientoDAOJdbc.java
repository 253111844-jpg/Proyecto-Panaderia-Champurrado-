package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.MovimientoDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Movimiento;
import mx.edu.upmh.poo.panaderia.modelo.TipoMovimiento;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class MovimientoDAOJdbc implements MovimientoDAO {

    @Override
    public int registrar(int idProducto, int idUsuario, TipoMovimiento tipo, int cantidad, String observacion) {
        return Sql.insertar("INSERT INTO movimientos_inventario (id_producto, id_usuario, tipo_movimiento, cantidad, "
                + "observacion) VALUES (?, ?, ?, ?, ?)", idProducto, idUsuario, tipo.name(), cantidad, observacion);
    }

    @Override
    public int existencia(int idProducto) {
        return Sql.consultar("SELECT stock_actual FROM v_stock_productos WHERE id_producto = ?",
                rs -> rs.getInt(1), idProducto).stream().findFirst().orElse(0);
    }

    @Override
    public List<Movimiento> listar(LocalDate desde, LocalDate hasta) {
        return Sql.consultar("SELECT m.id_movimiento, m.fecha_hora, p.codigo, p.nombre, m.tipo_movimiento, "
                        + "m.cantidad, u.nombre_completo, m.observacion FROM movimientos_inventario m "
                        + "JOIN productos p ON p.id_producto = m.id_producto "
                        + "JOIN usuarios u ON u.id_usuario = m.id_usuario "
                        + "WHERE m.fecha_hora >= ? AND m.fecha_hora < ? ORDER BY m.id_movimiento DESC LIMIT 500",
                rs -> new Movimiento(rs.getInt(1), rs.getObject(2, LocalDateTime.class), rs.getString(3),
                        rs.getString(4), TipoMovimiento.valueOf(rs.getString(5)), rs.getInt(6), rs.getString(7),
                        rs.getString(8)),
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }
}
