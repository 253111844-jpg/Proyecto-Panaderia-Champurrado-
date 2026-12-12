package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Proveedor;

import java.util.List;
import java.util.Optional;

public interface ProveedorDAO {
    List<Proveedor> listar(boolean incluirInactivos);

    Optional<Proveedor> buscar(int id);

    int crear(Proveedor p);

    void actualizar(Proveedor p);

    void cambiarActivo(int id, boolean activo);
}
