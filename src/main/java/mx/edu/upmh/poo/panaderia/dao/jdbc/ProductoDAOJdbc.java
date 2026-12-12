package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.ProductoDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Producto;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProductoDAOJdbc implements ProductoDAO {

    private static final String BASE = "SELECT p.id_producto, p.codigo, p.nombre, c.nombre_categoria, "
            + "p.precio_unitario, s.stock_actual FROM productos p "
            + "JOIN categorias c ON c.id_categoria = p.id_categoria "
            + "JOIN v_stock_productos s ON s.id_producto = p.id_producto WHERE p.activo = TRUE";

    private static Producto mapear(ResultSet rs) throws SQLException {
        return new Producto(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getString(4),
                rs.getBigDecimal(5), rs.getInt(6));
    }

    @Override
    public List<Producto> listarActivos() {
        return Sql.consultar(BASE + " ORDER BY c.id_categoria, p.nombre", ProductoDAOJdbc::mapear);
    }

    @Override
    public Optional<Producto> buscarActivoPorCodigo(String codigo) {
        return Sql.consultar(BASE + " AND p.codigo = ?", ProductoDAOJdbc::mapear, codigo).stream().findFirst();
    }

    @Override
    public Optional<Producto> buscarActivo(int id) {
        return Sql.consultar(BASE + " AND p.id_producto = ?", ProductoDAOJdbc::mapear, id).stream().findFirst();
    }
}
