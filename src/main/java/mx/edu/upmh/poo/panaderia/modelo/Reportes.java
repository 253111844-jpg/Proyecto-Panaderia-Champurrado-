package mx.edu.upmh.poo.panaderia.modelo;

import mx.edu.upmh.poo.panaderia.util.Formatos;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Filas de los reportes. Son solo lectura y salen de consultas sobre las vistas. */
public final class Reportes {
    private Reportes() { }

    public record Corte(LocalDate fecha, String usuario, int numVentas, BigDecimal total, int piezas) {
        public String fechaTexto() {
            return Formatos.fecha(fecha);
        }
    }

    public record MasVendido(String codigo, String nombre, int piezas, BigDecimal importe) { }

    public record StockBajo(String codigo, String nombre, int stock, int minimo) { }

    public record CompraProveedor(String proveedor, int numCompras, BigDecimal total) { }

    public record Inventario(String codigo, String nombre, int stock, BigDecimal costo, BigDecimal valor) { }
}
