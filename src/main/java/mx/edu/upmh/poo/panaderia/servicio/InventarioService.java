package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.MovimientoDAO;
import mx.edu.upmh.poo.panaderia.dao.ProductoDAO;
import mx.edu.upmh.poo.panaderia.modelo.Movimiento;
import mx.edu.upmh.poo.panaderia.modelo.Producto;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.TipoMovimiento;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.time.LocalDate;
import java.util.List;

/** Producción (tandas), merma (al cierre) y ajuste (conteo físico, con motivo). */
public class InventarioService {

    private final MovimientoDAO movimientos;
    private final ProductoDAO productos;

    public InventarioService(MovimientoDAO movimientos, ProductoDAO productos) {
        this.movimientos = movimientos;
        this.productos = productos;
    }

    /** Valida y registra. Devuelve el producto para armar el mensaje de confirmación. */
    public Producto registrar(Usuario usuario, TipoMovimiento tipo, String codigo, Integer cantidad, String observacion)
            throws ValidacionException {
        if (tipo == null) {
            throw new ValidacionException("Elige el tipo de movimiento.");
        }
        if (tipo == TipoMovimiento.AJUSTE && usuario.rol() != Rol.ADMIN) {
            throw new ValidacionException("Solo el administrador puede registrar ajustes.");
        }
        Producto p = productos.buscarActivoPorCodigo(codigo == null ? "" : codigo.trim().toUpperCase())
                .orElseThrow(() -> new ValidacionException("No existe un producto activo con el código "
                        + (codigo == null ? "" : codigo.trim()) + "."));
        String nota = observacion == null ? "" : observacion.trim();
        if (nota.length() > 200) {
            throw new ValidacionException("La observación admite máximo 200 caracteres.");
        }
        if (cantidad == null) {
            throw new ValidacionException("La cantidad debe ser un número entero.");
        }
        int existencia = movimientos.existencia(p.id());
        switch (tipo) {
            case PRODUCCION -> {
                if (cantidad <= 0) {
                    throw new ValidacionException("La producción debe ser un entero mayor a cero.");
                }
            }
            case MERMA -> {
                if (cantidad <= 0) {
                    throw new ValidacionException("La merma debe ser un entero mayor a cero.");
                }
                if (cantidad > existencia) {
                    throw new ValidacionException("La merma (" + cantidad + ") no puede ser mayor que la existencia ("
                            + existencia + ") de " + p.nombre() + ".");
                }
            }
            case AJUSTE -> {
                if (cantidad == 0) {
                    throw new ValidacionException("El ajuste no puede ser cero: usa + para sumar y - para restar.");
                }
                if (nota.length() < 3) {
                    throw new ValidacionException("El ajuste requiere el motivo (por ejemplo, conteo físico).");
                }
                if (existencia + cantidad < 0) {
                    throw new ValidacionException("El ajuste dejaría la existencia de " + p.nombre()
                            + " en negativo (hay " + existencia + ").");
                }
            }
        }
        movimientos.registrar(p.id(), usuario.id(), tipo, cantidad, nota.isEmpty() ? null : nota);
        return p;
    }

    public int existencia(int idProducto) {
        return movimientos.existencia(idProducto);
    }

    public List<Movimiento> listar(LocalDate desde, LocalDate hasta) {
        return movimientos.listar(desde, hasta);
    }
}
