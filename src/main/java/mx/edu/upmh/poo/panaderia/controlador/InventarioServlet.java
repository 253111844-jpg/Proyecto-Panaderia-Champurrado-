package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.upmh.poo.panaderia.dao.jdbc.MovimientoDAOJdbc;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ProductoDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Producto;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.TipoMovimiento;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;
import mx.edu.upmh.poo.panaderia.servicio.InventarioService;
import mx.edu.upmh.poo.panaderia.servicio.ProductoService;
import mx.edu.upmh.poo.panaderia.servicio.ReporteService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Producción, merma y ajuste. ADMIN registra los tres; PANADERO solo producción y merma. */
@WebServlet("/inventario")
public class InventarioServlet extends HttpServlet {

    private InventarioService inventario;
    private ProductoService productos;

    @Override
    public void init() {
        ProductoDAOJdbc productoDAO = new ProductoDAOJdbc();
        inventario = new InventarioService(new MovimientoDAOJdbc(), productoDAO);
        productos = new ProductoService(productoDAO);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.moverFlash(req, "form");
        Usuario u = Web.usuario(req);
        ReporteService.Periodo p;
        try {
            p = ReporteService.periodo(req.getParameter("desde"), req.getParameter("hasta"), LocalDate.now());
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            p = new ReporteService.Periodo(LocalDate.now(), LocalDate.now());
        }
        // Valores iniciales del formulario (por ejemplo, al venir de un producto recién creado).
        if (req.getAttribute("form") == null) {
            Map<String, String> form = new HashMap<>();
            form.put("codigo", Web.texto(req.getParameter("codigo")));
            form.put("tipo", Web.texto(req.getParameter("tipo")));
            form.put("observacion", Web.texto(req.getParameter("observacion")));
            req.setAttribute("form", form);
        }
        req.setAttribute("periodo", p);
        req.setAttribute("tipos", u.rol() == Rol.ADMIN ? List.of(TipoMovimiento.values())
                : List.of(TipoMovimiento.PRODUCCION, TipoMovimiento.MERMA));
        req.setAttribute("productos", productos.buscarTodos());
        req.setAttribute("movimientos", inventario.listar(p.desde(), p.hasta()));
        req.getRequestDispatcher("/WEB-INF/vistas/inventario.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        TipoMovimiento tipo = tipo(req.getParameter("tipo"));
        String codigo = Web.texto(req.getParameter("codigo"));
        String observacion = Web.texto(req.getParameter("observacion"));
        try {
            Producto p = inventario.registrar(Web.usuario(req), tipo, codigo,
                    Web.entero(req.getParameter("cantidad")), observacion);
            Web.flash(req, "mensaje", tipo.etiqueta() + (tipo == TipoMovimiento.AJUSTE ? " registrado: " : " registrada: ") + p.nombre() + " (" + p.codigo()
                    + "). Existencia actual: " + inventario.existencia(p.id()) + ".");
        } catch (ValidacionException e) {
            Web.flash(req, "error", e.getMessage());
            Map<String, String> form = new HashMap<>();
            form.put("codigo", codigo);
            form.put("tipo", tipo == null ? "" : tipo.name());
            form.put("cantidad", Web.texto(req.getParameter("cantidad")));
            form.put("observacion", observacion);
            Web.flash(req, "form", form);
        }
        resp.sendRedirect(req.getContextPath() + "/inventario");
    }

    private static TipoMovimiento tipo(String texto) {
        try {
            return TipoMovimiento.valueOf(texto);
        } catch (RuntimeException e) {
            return null;
        }
    }
}
