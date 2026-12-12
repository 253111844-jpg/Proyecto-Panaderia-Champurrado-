package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.upmh.poo.panaderia.dao.jdbc.VentaDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.servicio.ReciboTxt;
import mx.edu.upmh.poo.panaderia.servicio.VentaService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

/** Reimpresión del recibo desde la base: en pantalla o como descarga .txt. */
@WebServlet("/recibo")
public class ReciboServlet extends HttpServlet {

    private VentaService ventas;

    @Override
    public void init() {
        ventas = new VentaService(new VentaDAOJdbc(), List.of());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Optional<Venta> v = ventas.buscar(Web.entero(req.getParameter("id"), 0));
        if (v.isEmpty()) {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND, "La venta no existe.");
            return;
        }
        String texto = ReciboTxt.texto(v.get());
        if ("1".equals(req.getParameter("descargar"))) {
            resp.setContentType("text/plain;charset=UTF-8");
            resp.setHeader("Content-Disposition", "attachment; filename=\"recibo_" + v.get().folio() + ".txt\"");
            resp.getOutputStream().write(texto.getBytes(StandardCharsets.UTF_8));
            return;
        }
        req.setAttribute("venta", v.get());
        req.setAttribute("texto", texto);
        req.getRequestDispatcher("/WEB-INF/vistas/recibo.jsp").forward(req, resp);
    }
}
