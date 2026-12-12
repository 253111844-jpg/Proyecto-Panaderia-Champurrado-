package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.ReporteDAO;
import mx.edu.upmh.poo.panaderia.modelo.Reportes;
import mx.edu.upmh.poo.panaderia.util.Csv;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

/** Reportes de solo lectura con filtro por fechas y exportación a CSV. */
public class ReporteService {

    public static final List<String> TIPOS = List.of("corte", "masvendidos", "stockbajo", "proveedores", "inventario");
    private static final int MAX_DIAS = 366;
    private final ReporteDAO dao;

    public ReporteService(ReporteDAO dao) {
        this.dao = dao;
    }

    /** Periodo de consulta, con ambos extremos incluidos. */
    public record Periodo(LocalDate desde, LocalDate hasta) { }

    /** Lee las fechas del formulario (aaaa-mm-dd). Si faltan, usa hoy. */
    public static Periodo periodo(String desde, String hasta, LocalDate hoy) throws ValidacionException {
        LocalDate d = fecha(desde, hoy);
        LocalDate h = fecha(hasta, d.isAfter(hoy) ? d : hoy);
        if (d.isAfter(h)) {
            throw new ValidacionException("La fecha inicial no puede ser posterior a la final.");
        }
        if (ChronoUnit.DAYS.between(d, h) >= MAX_DIAS) {
            throw new ValidacionException("El periodo máximo es de un año.");
        }
        return new Periodo(d, h);
    }

    private static LocalDate fecha(String texto, LocalDate porDefecto) throws ValidacionException {
        if (texto == null || texto.isBlank()) {
            return porDefecto;
        }
        try {
            return LocalDate.parse(texto.trim());
        } catch (DateTimeParseException e) {
            throw new ValidacionException("Fecha inválida: " + texto + ". Usa el formato aaaa-mm-dd.");
        }
    }

    public List<Reportes.Corte> corte(Periodo p) {
        return dao.corte(p.desde(), p.hasta());
    }

    public List<Reportes.MasVendido> masVendidos(Periodo p) {
        return dao.masVendidos(p.desde(), p.hasta(), 50);
    }

    public List<Reportes.StockBajo> stockBajo() {
        return dao.stockBajo();
    }

    public List<Reportes.CompraProveedor> comprasPorProveedor(Periodo p) {
        return dao.comprasPorProveedor(p.desde(), p.hasta());
    }

    public List<Reportes.Inventario> inventarioValorizado() {
        return dao.inventarioValorizado();
    }

    /** Filas del reporte pedido, listas para la tabla de la vista. */
    public List<?> datos(String tipo, Periodo p) {
        return switch (tipo) {
            case "masvendidos" -> masVendidos(p);
            case "stockbajo" -> stockBajo();
            case "proveedores" -> comprasPorProveedor(p);
            case "inventario" -> inventarioValorizado();
            default -> corte(p);
        };
    }

    /** El mismo reporte en CSV. */
    public String csv(String tipo, Periodo p) {
        List<List<Object>> filas = new ArrayList<>();
        List<String> columnas;
        switch (tipo) {
            case "masvendidos" -> {
                columnas = List.of("Código", "Producto", "Piezas", "Importe");
                masVendidos(p).forEach(r -> filas.add(List.of(r.codigo(), r.nombre(), r.piezas(), r.importe())));
            }
            case "stockbajo" -> {
                columnas = List.of("Código", "Producto", "Existencia", "Stock mínimo");
                stockBajo().forEach(r -> filas.add(List.of(r.codigo(), r.nombre(), r.stock(), r.minimo())));
            }
            case "proveedores" -> {
                columnas = List.of("Proveedor", "Compras", "Total comprado");
                comprasPorProveedor(p).forEach(r -> filas.add(List.of(r.proveedor(), r.numCompras(), r.total())));
            }
            case "inventario" -> {
                columnas = List.of("Código", "Producto", "Existencia", "Costo unitario", "Valor a costo");
                inventarioValorizado().forEach(r -> filas.add(List.of(r.codigo(), r.nombre(), r.stock(), r.costo(),
                        r.valor())));
            }
            default -> {
                columnas = List.of("Fecha", "Usuario", "Ventas", "Piezas", "Total vendido");
                corte(p).forEach(r -> filas.add(List.of(r.fechaTexto(), r.usuario(), r.numVentas(), r.piezas(),
                        r.total())));
            }
        }
        return Csv.generar(columnas, filas);
    }

    /** Totales del corte: dinero, número de ventas y piezas del periodo. */
    public static Reportes.Corte totalCorte(List<Reportes.Corte> filas) {
        BigDecimal total = filas.stream().map(Reportes.Corte::total).reduce(BigDecimal.ZERO, BigDecimal::add);
        int ventas = filas.stream().mapToInt(Reportes.Corte::numVentas).sum();
        int piezas = filas.stream().mapToInt(Reportes.Corte::piezas).sum();
        return new Reportes.Corte(null, "Total", ventas, total, piezas);
    }
}
