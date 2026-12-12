package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Categoria;
import mx.edu.upmh.poo.panaderia.modelo.ProductoFicha;

import java.util.List;
import java.util.Optional;

public interface CatalogoDAO {
    List<ProductoFicha> listar(String busqueda, boolean incluirInactivos);

    Optional<ProductoFicha> buscarPorId(int id);

    int crear(ProductoFicha producto);

    void actualizar(ProductoFicha producto);

    void cambiarActivo(int id, boolean activo);

    List<Categoria> categorias();
}