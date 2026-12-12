package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.ProveedorDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Proveedor;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class ProveedorService {

    private static final Pattern TELEFONO = Pattern.compile("[0-9 +()-]{7,20}");
    private final ProveedorDAO dao;

    public ProveedorService(ProveedorDAO dao) {
        this.dao = dao;
    }

    public List<Proveedor> listar(boolean incluirInactivos) {
        return dao.listar(incluirInactivos);
    }

    public Optional<Proveedor> buscar(int id) {
        return dao.buscar(id);
    }

    /** Un proveedor con compras no se borra: se desactiva. */
    public void cambiarActivo(int id, boolean activo) {
        dao.cambiarActivo(id, activo);
    }

    /** Si el id es 0 lo crea; si no, lo actualiza. */
    public void guardar(Proveedor p) throws ValidacionException {
        String nombre = p.nombre() == null ? "" : p.nombre().trim();
        if (nombre.isEmpty() || nombre.length() > 100) {
            throw new ValidacionException("El nombre del proveedor es obligatorio (máximo 100 caracteres).");
        }
        String telefono = p.telefono() == null || p.telefono().isBlank() ? null : p.telefono().trim();
        if (telefono != null && !TELEFONO.matcher(telefono).matches()) {
            throw new ValidacionException("El teléfono admite de 7 a 20 dígitos, espacios, +, paréntesis o guiones.");
        }
        Proveedor limpio = new Proveedor(p.id(), nombre, telefono, p.activo());
        try {
            if (p.id() == 0) {
                dao.crear(limpio);
            } else {
                dao.actualizar(limpio);
            }
        } catch (IllegalStateException e) {
            if (Sql.esDuplicado(e)) {
                throw new ValidacionException("Ya existe un proveedor llamado " + nombre + ".");
            }
            throw e;
        }
    }
}
