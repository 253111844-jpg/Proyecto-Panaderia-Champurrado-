package mx.edu.upmh.poo.panaderia.servicio;

import at.favre.lib.crypto.bcrypt.BCrypt;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.dao.UsuarioDAO;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

import static mx.edu.upmh.poo.panaderia.servicio.AutenticacionService.LONGITUD_MINIMA_CLAVE;
import static mx.edu.upmh.poo.panaderia.servicio.AutenticacionService.USUARIO_SISTEMA;

public class UsuarioService {

    private static final Pattern LOGIN = Pattern.compile("[a-z0-9._-]{3,50}");
    private final UsuarioDAO dao;

    public UsuarioService(UsuarioDAO dao) {
        this.dao = dao;
    }

    /** Oculta el usuario técnico "sistema", que solo firma la carga inicial de datos. */
    public List<Usuario> listar() {
        return dao.listar().stream().filter(u -> !esSistema(u)).toList();
    }

    /** Tampoco se puede abrir "sistema" escribiendo su id en la URL. */
    public Optional<Usuario> buscar(int id) {
        return dao.buscarPorId(id).filter(u -> !esSistema(u));
    }

    public void crear(String nombre, String usuario, String clave, Rol rol) throws ValidacionException {
        String nombreLimpio = nombreValido(nombre);
        String login = usuario == null ? "" : usuario.trim().toLowerCase();
        if (!LOGIN.matcher(login).matches()) {
            throw new ValidacionException("El usuario debe tener de 3 a 50 caracteres: minúsculas, números, punto, guion o guion bajo.");
        }
        if (login.equals(USUARIO_SISTEMA)) {
            throw new ValidacionException("El nombre de usuario \"" + USUARIO_SISTEMA + "\" está reservado.");
        }
        claveValida(clave);
        if (rol == null) {
            throw new ValidacionException("Elige un rol.");
        }
        try {
            dao.crear(new Usuario(0, nombreLimpio, login, hash(clave), rol, true));
        } catch (IllegalStateException e) {
            if (Sql.esDuplicado(e)) {
                throw new ValidacionException("Ya existe el usuario " + login + ".");
            }
            throw e;
        }
    }

    public void actualizar(int id, String nombre, Rol rol, boolean activo) throws ValidacionException {
        Usuario actual = existente(id);
        if (rol == null) {
            throw new ValidacionException("Elige un rol.");
        }
        String nombreLimpio = nombreValido(nombre);
        boolean dejaDeSerAdmin = actual.activo() && actual.rol() == Rol.ADMIN && (!activo || rol != Rol.ADMIN);
        if (dejaDeSerAdmin && dao.contarAdminsActivos() <= 1) {
            throw new ValidacionException("Debe quedar al menos un administrador activo.");
        }
        dao.actualizar(id, nombreLimpio, rol, activo);
    }

    public void cambiarClave(int id, String clave) throws ValidacionException {
        claveValida(clave);
        existente(id);
        dao.cambiarClave(id, hash(clave));
    }

    /** Busca el usuario para modificarlo; "sistema" se trata como inexistente. */
    private Usuario existente(int id) throws ValidacionException {
        return buscar(id).orElseThrow(() -> new ValidacionException("El usuario no existe."));
    }

    private static boolean esSistema(Usuario u) {
        return USUARIO_SISTEMA.equals(u.usuario());
    }

    private static String hash(String clave) {
        return BCrypt.withDefaults().hashToString(12, clave.toCharArray());
    }

    private static void claveValida(String clave) throws ValidacionException {
        if (clave == null || clave.length() < LONGITUD_MINIMA_CLAVE) {
            throw new ValidacionException("La contraseña debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres.");
        }
    }

    private static String nombreValido(String nombre) throws ValidacionException {
        String limpio = nombre == null ? "" : nombre.trim();
        if (limpio.isEmpty() || limpio.length() > 100) {
            throw new ValidacionException("El nombre es obligatorio (máximo 100 caracteres).");
        }
        return limpio;
    }
}
