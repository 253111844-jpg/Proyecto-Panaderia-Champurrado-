package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ReporteDAOJdbc;
import mx.edu.upmh.poo.panaderia.dao.jdbc.VentaDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Reportes;
import mx.edu.upmh.poo.panaderia.servicio.RegistroVentasExcel;
import mx.edu.upmh.poo.panaderia.servicio.ReporteService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;
import mx.edu.upmh.poo.panaderia.servicio.VentaService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

/** Corte por fecha, más vendidos, stock bajo, compras por proveedor e inventario valorizado. */
@WebServlet("/reportes")
public class ReporteServlet extends HttpServlet {

    private ReporteService reportes;
    private VentaService ventas;

    @Override
    public void init() {
        reportes = new ReporteService(new ReporteDAOJdbc());
        ventas = new VentaService(new VentaDAOJdbc(), List.of());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Sin parámetro (enlace del menú) se muestra el corte. List.of(...).contains(null) lanza excepción: se revisa antes.
        String pedido = req.getParameter("tipo");
        String tipo = pedido != null && ReporteService.TIPOS.contains(pedido) ? pedido : "corte";
        ReporteService.Periodo p;
        try {
            p = ReporteService.periodo(req.getParameter("desde"), req.getParameter("hasta"), LocalDate.now());
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            p = new ReporteService.Periodo(LocalDate.now(), LocalDate.now());
        }
        String nombre = "reporte_" + tipo + "_" + p.desde() + "_" + p.hasta();
        String formato = String.valueOf(req.getParameter("formato"));
        if ("csv".equals(formato)) {
            resp.setContentType("text/csv;charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"" + nombre + ".csv\"");
            resp.getOutputStream().write(reportes.csv(tipo, p).getBytes(StandardCharsets.UTF_8));
            return;
        }
        if ("xlsx".equals(formato)) {
            // Excel de las ventas del periodo, generado desde la base (no depende del registro acumulado).
            resp.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            resp.setHeader("Content-Disposition", "attachment; filename=\"ventas_" + p.desde() + "_" + p.hasta() + ".xlsx\"");
            RegistroVentasExcel.escribirLibro(ventas.listarCompletas(p.desde(), p.hasta()), resp.getOutputStream());
            return;
        }
        List<?> filas = reportes.datos(tipo, p);
        req.setAttribute("tipo", tipo);
        req.setAttribute("periodo", p);
        req.setAttribute("filas", filas);
        if ("corte".equals(tipo)) {
            @SuppressWarnings("unchecked")
            List<Reportes.Corte> corte = (List<Reportes.Corte>) filas;
            req.setAttribute("totalCorte", ReporteService.totalCorte(corte));
        }
        req.getRequestDispatcher("/WEB-INF/vistas/reportes.jsp").forward(req, resp);
    }
}
