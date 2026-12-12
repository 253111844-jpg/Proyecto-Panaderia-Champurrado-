package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.CompraDAO;
import mx.edu.upmh.poo.panaderia.dao.ConflictoException;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Compra;
import mx.edu.upmh.poo.panaderia.modelo.LineaCompra;

import java.sql.PreparedStatement;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public class CompraDAOJdbc implements CompraDAO {

    @Override
    public int registrar(int idProveedor, int idUsuario, String folio, List<LineaCompra> lineas) {
        try {
            return Sql.transaccion(c -> {
                int id = Sql.insertar(c, "INSERT INTO compras (id_proveedor, id_usuario, folio) VALUES (?, ?, ?)",
                        idProveedor, idUsuario, folio);
                try (PreparedStatement ps = c.prepareStatement("INSERT INTO detalle_compras "
                        + "(id_compra, id_producto, cantidad, costo_unitario) VALUES (?, ?, ?, ?)")) {
                    for (LineaCompra l : lineas) {
                        ps.setInt(1, id);
                        ps.setInt(2, l.idProducto());
                        ps.setInt(3, l.cantidad());
                        ps.setBigDecimal(4, l.costoUnitario());
                        ps.addBatch();
                    }
                    ps.executeBatch();
                }
                return id;
            });
        } catch (ConflictoException e) {
            throw new IllegalStateException(e);   // este trabajo no genera conflictos de negocio
        }
    }

    @Override
    public List<Compra> listar(LocalDate desde, LocalDate hasta) {
        return Sql.consultar("SELECT t.id_compra, pr.nombre, t.folio, t.fecha_hora, t.estado, u.nombre_completo, "
                        + "t.total FROM v_compras_totales t "
                        + "JOIN proveedores pr ON pr.id_proveedor = t.id_proveedor "
                        + "JOIN usuarios u ON u.id_usuario = t.id_usuario "
                        + "WHERE t.fecha_hora >= ? AND t.fecha_hora < ? ORDER BY t.id_compra DESC",
                rs -> new Compra(rs.getInt(1), rs.getString(2), rs.getString(3),
                        rs.getObject(4, LocalDateTime.class), rs.getString(5), rs.getString(6), rs.getBigDecimal(7)),
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
    }

    @Override
    public boolean cancelar(int idCompra) {
        return Sql.actualizar("UPDATE compras SET estado = 'CANCELADA' WHERE id_compra = ? AND estado = 'RECIBIDA'",
                idCompra) == 1;
    }
}
