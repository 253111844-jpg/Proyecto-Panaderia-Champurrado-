package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Producto;

import java.util.List;
import java.util.Optional;

public interface ProductoDAO {
    /** Productos activos con su existencia, ordenados por categoría y nombre. */
    List<Producto> listarActivos();

    /** Producto activo por código exacto (sin distinguir mayúsculas). */
    Optional<Producto> buscarActivoPorCodigo(String codigo);

    /** Producto activo por id. */
    Optional<Producto> buscarActivo(int id);
}
