package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Movimiento;
import mx.edu.upmh.poo.panaderia.modelo.TipoMovimiento;

import java.time.LocalDate;
import java.util.List;

public interface MovimientoDAO {
    /** Inserta el movimiento y devuelve su id. */
    int registrar(int idProducto, int idUsuario, TipoMovimiento tipo, int cantidad, String observacion);

    /** Existencia actual de un producto. */
    int existencia(int idProducto);

    /** Movimientos del periodo, más recientes primero. */
    List<Movimiento> listar(LocalDate desde, LocalDate hasta);
}
