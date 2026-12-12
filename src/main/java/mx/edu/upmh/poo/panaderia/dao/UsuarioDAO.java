package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.util.List;
import java.util.Optional;

public interface UsuarioDAO {
    Optional<Usuario> buscarPorUsuario(String usuario);

    long contarActivos();

    void crear(Usuario usuario);

    List<Usuario> listar();

    Optional<Usuario> buscarPorId(int id);

    void actualizar(int id, String nombreCompleto, Rol rol, boolean activo);

    void cambiarClave(int id, String hash);

    long contarAdminsActivos();
}