package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.CompraDAO;
import mx.edu.upmh.poo.panaderia.dao.ProductoDAO;
import mx.edu.upmh.poo.panaderia.dao.ProveedorDAO;
import mx.edu.upmh.poo.panaderia.dao.Sql;
import mx.edu.upmh.poo.panaderia.modelo.Compra;
import mx.edu.upmh.poo.panaderia.modelo.LineaCompra;
import mx.edu.upmh.poo.panaderia.modelo.Producto;
import mx.edu.upmh.poo.panaderia.modelo.Proveedor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.regex.Pattern;

/** Compras a proveedores. Una compra RECIBIDA suma a la existencia a través de v_stock_productos. */
public class CompraService {

    private static final Pattern FOLIO = Pattern.compile("[A-Z0-9-]{1,20}");
    private final CompraDAO compras;
    private final ProveedorDAO proveedores;
    private final ProductoDAO productos;

    public CompraService(CompraDAO compras, ProveedorDAO proveedores, ProductoDAO productos) {
        this.compras = compras;
        this.proveedores = proveedores;
        this.productos = productos;
    }

    /** Valida un renglón antes de agregarlo a la captura. El costo es el que cobró el proveedor. */
    public LineaCompra renglon(String codigo, Integer cantidad, BigDecimal costo) throws ValidacionException {
        Producto p = productos.buscarActivoPorCodigo(codigo == null ? "" : codigo.trim().toUpperCase())
                .orElseThrow(() -> new ValidacionException("No existe un producto activo con el código "
                        + (codigo == null ? "" : codigo.trim()) + "."));
        if (cantidad == null || cantidad <= 0) {
            throw new ValidacionException("La cantidad debe ser un entero mayor a cero.");
        }
        if (costo == null || costo.signum() < 0) {
            throw new ValidacionException("El costo debe ser un número mayor o igual a cero.");
        }
        if (costo.stripTrailingZeros().scale() > 2) {
            throw new ValidacionException("El costo admite máximo dos decimales.");
        }
        return new LineaCompra(p.id(), p.codigo(), p.nombre(), cantidad, costo.setScale(2));
    }

    public int registrar(int idUsuario, int idProveedor, String folio, List<LineaCompra> lineas)
            throws ValidacionException {
        Proveedor pr = proveedores.buscar(idProveedor)
                .orElseThrow(() -> new ValidacionException("Elige un proveedor."));
        if (!pr.activo()) {
            throw new ValidacionException("El proveedor " + pr.nombre() + " está inactivo.");
        }
        String f = folio == null ? "" : folio.trim().toUpperCase();
        if (!FOLIO.matcher(f).matches()) {
            throw new ValidacionException("El folio debe tener de 1 a 20 letras, números o guiones.");
        }
        if (lineas == null || lineas.isEmpty()) {
            throw new ValidacionException("Agrega al menos un producto a la compra.");
        }
        try {
            return compras.registrar(idProveedor, idUsuario, f, lineas);
        } catch (IllegalStateException e) {
            if (Sql.esDuplicado(e)) {
                throw new ValidacionException("Ya existe una compra con el folio " + f + ".");
            }
            throw e;
        }
    }

    public List<Compra> listar(LocalDate desde, LocalDate hasta) {
        return compras.listar(desde, hasta);
    }

    public void cancelar(int idCompra) throws ValidacionException {
        if (!compras.cancelar(idCompra)) {
            throw new ValidacionException("La compra no existe o ya estaba cancelada.");
        }
    }
}
