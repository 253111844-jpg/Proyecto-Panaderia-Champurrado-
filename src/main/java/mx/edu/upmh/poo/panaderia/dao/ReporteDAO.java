package mx.edu.upmh.poo.panaderia.dao;

import mx.edu.upmh.poo.panaderia.modelo.Reportes;

import java.time.LocalDate;
import java.util.List;

/** Consultas de solo lectura sobre las vistas de reportes. */
public interface ReporteDAO {
    List<Reportes.Corte> corte(LocalDate desde, LocalDate hasta);

    List<Reportes.MasVendido> masVendidos(LocalDate desde, LocalDate hasta, int limite);

    List<Reportes.StockBajo> stockBajo();

    List<Reportes.CompraProveedor> comprasPorProveedor(LocalDate desde, LocalDate hasta);

    List<Reportes.Inventario> inventarioValorizado();
}
