package mx.edu.upmh.poo.panaderia.dao.jdbc;

import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.dao.UsuarioDAO;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class UsuarioDAOJdbc implements UsuarioDAO {

    private static final String SELECT =
            "SELECT id_usuario, nombre_completo, usuario, contrasena_hash, rol, activo FROM usuarios";

    private static Usuario mapear(ResultSet rs) throws SQLException {
        return new Usuario(rs.getInt("id_usuario"), rs.getString("nombre_completo"), rs.getString("usuario"),
                rs.getString("contrasena_hash"), Rol.valueOf(rs.getString("rol")), rs.getBoolean("activo"));
    }

    @Override
    public Optional<Usuario> buscarPorUsuario(String usuario) {
        return Sql.consultar(SELECT + " WHERE usuario = ?", UsuarioDAOJdbc::mapear, usuario).stream().findFirst();
    }

    @Override
    public long contarActivos() {
        return Sql.consultar("SELECT COUNT(*) FROM usuarios WHERE activo = TRUE", rs -> rs.getLong(1)).get(0);
    }

    @Override
    public void crear(Usuario u) {
        Sql.actualizar("INSERT INTO usuarios (nombre_completo, usuario, contrasena_hash, rol, activo) "
                        + "VALUES (?, ?, ?, ?, ?)",
                u.nombreCompleto(), u.usuario(), u.contrasenaHash(), u.rol().name(), u.activo());
    }

    @Override
    public List<Usuario> listar() {
        return Sql.consultar(SELECT + " ORDER BY usuario", UsuarioDAOJdbc::mapear);
    }

    @Override
    public Optional<Usuario> buscarPorId(int id) {
        return Sql.consultar(SELECT + " WHERE id_usuario = ?", UsuarioDAOJdbc::mapear, id).stream().findFirst();
    }

    @Override
    public void actualizar(int id, String nombreCompleto, Rol rol, boolean activo) {
        Sql.actualizar("UPDATE usuarios SET nombre_completo = ?, rol = ?, activo = ? WHERE id_usuario = ?",
                nombreCompleto, rol.name(), activo, id);
    }

    @Override
    public void cambiarClave(int id, String hash) {
        Sql.actualizar("UPDATE usuarios SET contrasena_hash = ? WHERE id_usuario = ?", hash, id);
    }

    @Override
    public long contarAdminsActivos() {
        return Sql.consultar("SELECT COUNT(*) FROM usuarios WHERE rol = 'ADMIN' AND activo = TRUE",
                rs -> rs.getLong(1)).get(0);
    }
}