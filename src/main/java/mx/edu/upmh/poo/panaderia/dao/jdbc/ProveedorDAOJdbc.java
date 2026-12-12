package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.ProveedorDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Proveedor;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class ProveedorDAOJdbc implements ProveedorDAO {

    private static final String SELECT = "SELECT id_proveedor, nombre, telefono, activo FROM proveedores";

    private static Proveedor mapear(ResultSet rs) throws SQLException {
        return new Proveedor(rs.getInt(1), rs.getString(2), rs.getString(3), rs.getBoolean(4));
    }

    @Override
    public List<Proveedor> listar(boolean incluirInactivos) {
        return Sql.consultar(SELECT + (incluirInactivos ? "" : " WHERE activo = TRUE") + " ORDER BY nombre",
                ProveedorDAOJdbc::mapear);
    }

    @Override
    public Optional<Proveedor> buscar(int id) {
        return Sql.consultar(SELECT + " WHERE id_proveedor = ?", ProveedorDAOJdbc::mapear, id).stream().findFirst();
    }

    @Override
    public int crear(Proveedor p) {
        return Sql.insertar("INSERT INTO proveedores (nombre, telefono, activo) VALUES (?, ?, ?)",
                p.nombre(), p.telefono(), p.activo());
    }

    @Override
    public void actualizar(Proveedor p) {
        Sql.actualizar("UPDATE proveedores SET nombre = ?, telefono = ?, activo = ? WHERE id_proveedor = ?",
                p.nombre(), p.telefono(), p.activo(), p.id());
    }

    @Override
    public void cambiarActivo(int id, boolean activo) {
        Sql.actualizar("UPDATE proveedores SET activo = ? WHERE id_proveedor = ?", activo, id);
    }
}
