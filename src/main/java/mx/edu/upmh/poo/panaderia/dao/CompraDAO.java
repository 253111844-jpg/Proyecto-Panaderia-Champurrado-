package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Compra;
import mx.edu.upmh.poo.panaderia.modelo.LineaCompra;

import java.time.LocalDate;
import java.util.List;

public interface CompraDAO {
    /** Inserta compras y detalle_compras en una transacción. Devuelve el id de la compra. */
    int registrar(int idProveedor, int idUsuario, String folio, List<LineaCompra> lineas);

    List<Compra> listar(LocalDate desde, LocalDate hasta);

    /** Pasa a CANCELADA una compra RECIBIDA; su mercancía deja de sumar a la existencia. */
    boolean cancelar(int idCompra);
}
