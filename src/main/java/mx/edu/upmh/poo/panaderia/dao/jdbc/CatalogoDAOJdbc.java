package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.CatalogoDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Categoria;
import mx.edu.upmh.poo.panaderia.modelo.ProductoFicha;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CatalogoDAOJdbc implements CatalogoDAO {

    private static final String BASE = "SELECT p.id_producto, p.id_categoria, c.nombre_categoria, p.codigo, "
            + "p.nombre, p.precio_unitario, p.costo_unitario, p.stock_minimo, p.activo, s.stock_actual "
            + "FROM productos p JOIN categorias c ON c.id_categoria = p.id_categoria "
            + "JOIN v_stock_productos s ON s.id_producto = p.id_producto";

    private static ProductoFicha mapear(ResultSet rs) throws SQLException {
        return new ProductoFicha(rs.getInt(1), rs.getInt(2), rs.getString(3), rs.getString(4), rs.getString(5),
                rs.getBigDecimal(6), rs.getBigDecimal(7), rs.getInt(8), rs.getBoolean(9), rs.getInt(10));
    }

    @Override
    public List<ProductoFicha> listar(String busqueda, boolean incluirInactivos) {
        StringBuilder sql = new StringBuilder(BASE).append(" WHERE 1 = 1");
        List<Object> params = new ArrayList<>();
        if (!incluirInactivos) {
            sql.append(" AND p.activo = TRUE");
        }
        if (busqueda != null && !busqueda.isBlank()) {
            sql.append(" AND (p.codigo LIKE ? OR p.nombre LIKE ?)");
            String patron = "%" + busqueda.trim() + "%";
            params.add(patron);
            params.add(patron);
        }
        sql.append(" ORDER BY c.id_categoria, p.nombre");
        return Sql.consultar(sql.toString(), CatalogoDAOJdbc::mapear, params.toArray());
    }

    @Override
    public Optional<ProductoFicha> buscarPorId(int id) {
        return Sql.consultar(BASE + " WHERE p.id_producto = ?", CatalogoDAOJdbc::mapear, id).stream().findFirst();
    }

    @Override
    public int crear(ProductoFicha p) {
        return Sql.insertar("INSERT INTO productos (id_categoria, codigo, nombre, precio_unitario, "
                        + "costo_unitario, stock_minimo, activo) VALUES (?, ?, ?, ?, ?, ?, ?)",
                p.idCategoria(), p.codigo(), p.nombre(), p.precio(), p.costo(), p.stockMinimo(), p.activo());
    }

    @Override
    public void actualizar(ProductoFicha p) {
        Sql.actualizar("UPDATE productos SET id_categoria = ?, codigo = ?, nombre = ?, precio_unitario = ?, "
                        + "costo_unitario = ?, stock_minimo = ?, activo = ? WHERE id_producto = ?",
                p.idCategoria(), p.codigo(), p.nombre(), p.precio(), p.costo(), p.stockMinimo(), p.activo(), p.id());
    }

    @Override
    public void cambiarActivo(int id, boolean activo) {
        Sql.actualizar("UPDATE productos SET activo = ? WHERE id_producto = ?", activo, id);
    }

    @Override
    public List<Categoria> categorias() {
        return Sql.consultar("SELECT id_categoria, nombre_categoria FROM categorias ORDER BY id_categoria",
                rs -> new Categoria(rs.getInt(1), rs.getString(2)));
    }
}