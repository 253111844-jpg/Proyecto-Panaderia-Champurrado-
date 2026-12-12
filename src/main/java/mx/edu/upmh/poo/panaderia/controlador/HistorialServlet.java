package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.upmh.poo.panaderia.dao.jdbc.VentaDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.servicio.ReciboTxt;
import mx.edu.upmh.poo.panaderia.servicio.RegistroVentasExcel;
import mx.edu.upmh.poo.panaderia.servicio.ReporteService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;
import mx.edu.upmh.poo.panaderia.servicio.VentaException;
import mx.edu.upmh.poo.panaderia.servicio.VentaService;
import mx.edu.upmh.poo.panaderia.util.Rutas;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

/** Historial de ventas por fecha, reimpresión y cancelación (solo ADMIN). */
@WebServlet("/historial")
public class HistorialServlet extends HttpServlet {

    private VentaService ventas;

    @Override
    public void init() {
        ventas = new VentaService(new VentaDAOJdbc(),
                List.of(new ReciboTxt(Rutas.recibos()), new RegistroVentasExcel(Rutas.registroVentas())));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.moverFlash(req, "avisos");
        ReporteService.Periodo p;
        try {
            p = ReporteService.periodo(req.getParameter("desde"), req.getParameter("hasta"), LocalDate.now());
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            p = new ReporteService.Periodo(LocalDate.now(), LocalDate.now());
        }
        req.setAttribute("periodo", p);
        req.setAttribute("lista", ventas.listar(p.desde(), p.hasta()));
        req.getRequestDispatcher("/WEB-INF/vistas/historial.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        int id = Web.entero(req.getParameter("id"), 0);
        if ("cancelar".equals(req.getParameter("accion"))) {
            try {
                List<String> avisos = ventas.cancelar(id);
                Web.flash(req, "mensaje", "Venta " + Venta.folio(id)
                        + " cancelada. Sus productos regresaron a la existencia.");
                if (!avisos.isEmpty()) {
                    Web.flash(req, "avisos", avisos);
                }
            } catch (VentaException e) {
                Web.flash(req, "error", e.getMessage());
            }
        }
        resp.sendRedirect(req.getContextPath() + "/historial?desde=" + Web.url(Web.texto(req.getParameter("desde")))
                + "&hasta=" + Web.url(Web.texto(req.getParameter("hasta"))));
    }
}
