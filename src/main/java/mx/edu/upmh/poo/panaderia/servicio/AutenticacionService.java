package mx.edu.upmh.poo.panaderia.servicio;

import at.favre.lib.crypto.bcrypt.BCrypt;
import mx.edu.upmh.poo.panaderia.dao.UsuarioDAO;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.util.Optional;

public class AutenticacionService {

    /** Usuario técnico que firma la carga inicial de datos. Nunca inicia sesión ni se administra. */
    public static final String USUARIO_SISTEMA = "sistema";
    /** Misma longitud mínima que exige UsuarioService al crear o cambiar contraseñas. */
    public static final int LONGITUD_MINIMA_CLAVE = 8;

    private final UsuarioDAO dao;

    public AutenticacionService(UsuarioDAO dao) {
        this.dao = dao;
    }

    /** Devuelve el usuario solo si existe, está activo, no es "sistema" y la contraseña coincide con el hash. */
    public Optional<Usuario> autenticar(String usuario, String clave) {
        if (usuario == null || usuario.isBlank() || clave == null || clave.isEmpty()) {
            return Optional.empty();
        }
        String login = usuario.trim().toLowerCase();   // los usuarios se guardan en minúsculas
        if (login.equals(USUARIO_SISTEMA)) {
            return Optional.empty();
        }
        return dao.buscarPorUsuario(login)
                .filter(Usuario::activo)
                .filter(u -> BCrypt.verifyer().verify(clave.toCharArray(), u.contrasenaHash()).verified);
    }

    /**
     * Crea el usuario "admin" solo si todavía no hay usuarios activos (primer arranque).
     * Devuelve false si ya había usuarios; lanza ValidacionException si la contraseña es demasiado corta.
     */
    public boolean crearAdministradorInicial(String clave) throws ValidacionException {
        if (clave == null || clave.length() < LONGITUD_MINIMA_CLAVE) {
            throw new ValidacionException("ADMIN_PASSWORD debe tener al menos " + LONGITUD_MINIMA_CLAVE + " caracteres.");
        }
        if (dao.contarActivos() > 0) {
            return false;
        }
        String hash = BCrypt.withDefaults().hashToString(12, clave.toCharArray());
        dao.crear(new Usuario(0, "Administrador", "admin", hash, Rol.ADMIN, true));
        return true;
    }
}
