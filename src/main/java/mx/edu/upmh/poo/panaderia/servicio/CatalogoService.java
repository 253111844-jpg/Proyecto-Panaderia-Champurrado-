package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.CatalogoDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Categoria;
import mx.edu.upmh.poo.panaderia.modelo.ProductoFicha;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;

public class CatalogoService {

    private static final Pattern CODIGO = Pattern.compile("[A-Z0-9-]{1,20}");
    private final CatalogoDAO dao;

    public CatalogoService(CatalogoDAO dao) {
        this.dao = dao;
    }

    public List<ProductoFicha> listar(String busqueda, boolean incluirInactivos) {
        return dao.listar(busqueda, incluirInactivos);
    }

    public Optional<ProductoFicha> buscar(int id) {
        return dao.buscarPorId(id);
    }

    public List<Categoria> categorias() {
        return dao.categorias();
    }

    /** El producto no se borra nunca: se activa o desactiva para conservar el historial. */
    public void cambiarActivo(int id, boolean activo) {
        dao.cambiarActivo(id, activo);
    }

    /** Valida y guarda. Si el id es 0 crea el producto, si no, lo actualiza. */
    public void guardar(ProductoFicha p) throws ValidacionException {
        String codigo = p.codigo() == null ? "" : p.codigo().trim().toUpperCase();
        String nombre = p.nombre() == null ? "" : p.nombre().trim();
        if (!CODIGO.matcher(codigo).matches()) {
            throw new ValidacionException("El código debe tener de 1 a 20 letras, números o guiones.");
        }
        if (nombre.isEmpty() || nombre.length() > 100) {
            throw new ValidacionException("El nombre es obligatorio (máximo 100 caracteres).");
        }
        BigDecimal precio = dosDecimales(p.precio(), "El precio");
        BigDecimal costo = dosDecimales(p.costo(), "El costo");
        if (p.stockMinimo() < 0) {
            throw new ValidacionException("El stock mínimo debe ser un entero mayor o igual a cero.");
        }
        if (dao.categorias().stream().noneMatch(c -> c.id() == p.idCategoria())) {
            throw new ValidacionException("Elige una categoría.");
        }
        ProductoFicha limpio = new ProductoFicha(p.id(), p.idCategoria(), "", codigo, nombre, precio, costo,
                p.stockMinimo(), p.activo(), 0);
        try {
            if (p.id() == 0) {
                dao.crear(limpio);
            } else {
                dao.actualizar(limpio);
            }
        } catch (IllegalStateException e) {
            if (Sql.esDuplicado(e)) {
                throw new ValidacionException("Ya existe un producto con el código " + codigo + ".");
            }
            throw e;
        }
    }

    private static BigDecimal dosDecimales(BigDecimal valor, String campo) throws ValidacionException {
        if (valor == null || valor.signum() < 0) {
            throw new ValidacionException(campo + " debe ser un número mayor o igual a cero.");
        }
        if (valor.stripTrailingZeros().scale() > 2) {
            throw new ValidacionException(campo + " admite máximo dos decimales.");
        }
        return valor.setScale(2);
    }
}