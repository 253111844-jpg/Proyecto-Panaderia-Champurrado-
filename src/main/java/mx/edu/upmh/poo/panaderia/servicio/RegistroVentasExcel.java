package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;

/**
 * Registro de ventas en Excel (Apache POI). Hoja "Ventas": una fila por venta.
 * Hoja "Detalle": una fila por producto vendido. Se actualiza con cada venta y cancelación.
 */
public class RegistroVentasExcel implements SalidaVenta {

    private static final String[] COL_VENTAS =
            {"Folio", "Fecha y hora", "Atendió", "Piezas", "Total", "Efectivo", "Cambio", "Estado"};
    private static final String[] COL_DETALLE =
            {"Folio", "Fecha y hora", "Código", "Producto", "Cantidad", "Precio unitario", "Subtotal"};
    private static final int COL_ESTADO = 7;

    /** Un solo candado para todas las instancias: el archivo es uno solo. */
    private static final Object CANDADO = new Object();

    private final Path archivo;

    public RegistroVentasExcel(Path archivo) {
        this.archivo = archivo;
    }

    @Override
    public String nombre() {
        return "Registro de ventas en Excel";
    }

    /** Dos cajas no pueden reescribir el archivo al mismo tiempo: se serializa con CANDADO. */
    @Override
    public void registrar(Venta venta) throws IOException {
        synchronized (CANDADO) {
            registrarSinCandado(venta);
        }
    }

    private void registrarSinCandado(Venta venta) throws IOException {
        try (Workbook wb = abrir()) {
            Estilos e = new Estilos(wb);
            agregar(wb, e, venta);
            guardar(wb);
        } catch (IOException ex) {
            throw new IOException("no se pudo actualizar " + archivo.getFileName()
                    + " (¿está abierto en Excel?). La venta sí quedó guardada.", ex);
        }
    }

    @Override
    public void cancelada(Venta venta) throws IOException {
        synchronized (CANDADO) {
            marcarCancelada(venta);
        }
    }

    private void marcarCancelada(Venta venta) throws IOException {
        if (!Files.exists(archivo)) {
            return;
        }
        try (Workbook wb = abrir()) {
            Sheet hoja = wb.getSheet("Ventas");
            for (int i = 1; hoja != null && i <= hoja.getLastRowNum(); i++) {
                Row fila = hoja.getRow(i);
                Cell folio = fila == null ? null : fila.getCell(0);
                if (folio != null && folio.getCellType() == CellType.STRING
                        && venta.folio().equals(folio.getStringCellValue())) {
                    Cell estado = fila.getCell(COL_ESTADO);
                    (estado == null ? fila.createCell(COL_ESTADO) : estado).setCellValue(venta.estado());
                    guardar(wb);
                    return;
                }
            }
        } catch (IOException ex) {
            throw new IOException("no se pudo marcar la cancelación en " + archivo.getFileName()
                    + " (¿está abierto en Excel?).", ex);
        }
    }

    /** Libro nuevo con las ventas dadas; lo usa el reporte "Excel del día", generado desde la base. */
    public static void escribirLibro(List<Venta> ventas, OutputStream salida) throws IOException {
        try (Workbook wb = new XSSFWorkbook()) {
            Estilos e = new Estilos(wb);
            hojas(wb, e);
            for (Venta v : ventas) {
                agregar(wb, e, v);
            }
            wb.write(salida);
        }
    }

    private Workbook abrir() throws IOException {
        if (Files.exists(archivo)) {
            try (InputStream in = Files.newInputStream(archivo)) {
                return new XSSFWorkbook(in);
            }
        }
        Workbook wb = new XSSFWorkbook();
        hojas(wb, new Estilos(wb));
        return wb;
    }

    /** Escribe en un temporal y reemplaza: si algo falla, el archivo anterior no se pierde. */
    private void guardar(Workbook wb) throws IOException {
        Path carpeta = archivo.toAbsolutePath().getParent();
        Files.createDirectories(carpeta);
        Path tmp = Files.createTempFile(carpeta, "registro_", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(tmp)) {
                wb.write(out);
            }
            Files.move(tmp, archivo, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }

    private static void hojas(Workbook wb, Estilos e) {
        encabezado(wb.createSheet("Ventas"), COL_VENTAS, e);
        encabezado(wb.createSheet("Detalle"), COL_DETALLE, e);
    }

    private static void encabezado(Sheet hoja, String[] columnas, Estilos e) {
        Row fila = hoja.createRow(0);
        for (int i = 0; i < columnas.length; i++) {
            Cell c = fila.createCell(i);
            c.setCellValue(columnas[i]);
            c.setCellStyle(e.titulo);
            hoja.setColumnWidth(i, (i == 3 && columnas == COL_DETALLE) ? 34 * 256 : 18 * 256);
        }
        hoja.createFreezePane(0, 1);
    }

    private static void agregar(Workbook wb, Estilos e, Venta v) {
        Sheet ventas = wb.getSheet("Ventas");
        Row f = ventas.createRow(ventas.getLastRowNum() + 1);
        texto(f, 0, v.folio());
        fecha(f, 1, v, e);
        texto(f, 2, v.cajero());
        f.createCell(3).setCellValue(v.piezas());
        dinero(f, 4, v.total().doubleValue(), e);
        if (v.montoRecibido() != null) {
            dinero(f, 5, v.montoRecibido().doubleValue(), e);
            dinero(f, 6, v.cambio().doubleValue(), e);
        }
        texto(f, 7, v.estado());

        Sheet detalle = wb.getSheet("Detalle");
        for (LineaVenta l : v.lineas()) {
            Row d = detalle.createRow(detalle.getLastRowNum() + 1);
            texto(d, 0, v.folio());
            fecha(d, 1, v, e);
            texto(d, 2, l.codigo());
            texto(d, 3, l.nombre());
            d.createCell(4).setCellValue(l.cantidad());
            dinero(d, 5, l.precioUnitario().doubleValue(), e);
            dinero(d, 6, l.subtotal().doubleValue(), e);
        }
    }

    private static void texto(Row f, int col, String valor) {
        f.createCell(col).setCellValue(valor);
    }

    private static void fecha(Row f, int col, Venta v, Estilos e) {
        Cell c = f.createCell(col);
        c.setCellValue(v.fechaHora());
        c.setCellStyle(e.fecha);
    }

    private static void dinero(Row f, int col, double valor, Estilos e) {
        Cell c = f.createCell(col);
        c.setCellValue(valor);
        c.setCellStyle(e.dinero);
    }

    /**
     * Estilos del libro. Si el libro ya tiene ventas, reutiliza los de la primera fila de datos
     * (crear estilos en cada venta haría crecer el archivo sin límite).
     */
    private static final class Estilos {
        final CellStyle titulo;
        final CellStyle fecha;
        final CellStyle dinero;

        Estilos(Workbook wb) {
            Sheet ventas = wb.getSheet("Ventas");
            Row primera = ventas == null ? null : ventas.getRow(1);
            Row cabecera = ventas == null ? null : ventas.getRow(0);
            if (primera != null && primera.getCell(1) != null && primera.getCell(4) != null && cabecera != null) {
                titulo = cabecera.getCell(0).getCellStyle();
                fecha = primera.getCell(1).getCellStyle();
                dinero = primera.getCell(4).getCellStyle();
                return;
            }
            DataFormat formato = wb.createDataFormat();
            Font negrita = wb.createFont();
            negrita.setBold(true);
            titulo = wb.createCellStyle();
            titulo.setFont(negrita);
            fecha = wb.createCellStyle();
            fecha.setDataFormat(formato.getFormat("dd/mm/yyyy hh:mm"));
            dinero = wb.createCellStyle();
            dinero.setDataFormat(formato.getFormat("#,##0.00"));
        }
    }
}
