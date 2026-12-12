package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.dao.jdbc.CompraDAOJdbc;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ProductoDAOJdbc;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ProveedorDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.CapturaCompra;
import mx.edu.upmh.poo.panaderia.servicio.CompraService;
import mx.edu.upmh.poo.panaderia.servicio.ProductoService;
import mx.edu.upmh.poo.panaderia.servicio.ProveedorService;
import mx.edu.upmh.poo.panaderia.servicio.ReporteService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;

import java.io.IOException;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** Captura y registro de compras a proveedores; la captura vive en la sesión hasta registrarse. */
@WebServlet("/compras")
public class CompraServlet extends HttpServlet {

    private CompraService compras;
    private ProveedorService proveedores;
    private ProductoService productos;

    @Override
    public void init() {
        ProductoDAOJdbc productoDAO = new ProductoDAOJdbc();
        ProveedorDAOJdbc proveedorDAO = new ProveedorDAOJdbc();
        compras = new CompraService(new CompraDAOJdbc(), proveedorDAO, productoDAO);
        proveedores = new ProveedorService(proveedorDAO);
        productos = new ProductoService(productoDAO);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.moverFlash(req, "form");
        ReporteService.Periodo p;
        try {
            p = ReporteService.periodo(req.getParameter("desde"), req.getParameter("hasta"), LocalDate.now());
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            p = new ReporteService.Periodo(LocalDate.now(), LocalDate.now());
        }
        req.setAttribute("periodo", p);
        req.setAttribute("captura", captura(req.getSession()));
        req.setAttribute("proveedores", proveedores.listar(false));
        req.setAttribute("productos", productos.buscarTodos());
        req.setAttribute("lista", compras.listar(p.desde(), p.hasta()));
        req.getRequestDispatcher("/WEB-INF/vistas/compras.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        CapturaCompra captura = captura(req.getSession());
        try {
            switch (String.valueOf(req.getParameter("accion"))) {
                case "agregar" -> captura.agregar(compras.renglon(req.getParameter("codigo"),
                        Web.entero(req.getParameter("cantidad")), Web.decimal(req.getParameter("costo"))));
                case "quitar" -> captura.quitar(Web.entero(req.getParameter("id"), 0));
                case "vaciar" -> captura.vaciar();
                case "registrar" -> {
                    int id = compras.registrar(Web.usuario(req).id(), Web.entero(req.getParameter("idProveedor"), 0),
                            req.getParameter("folio"), captura.getLineas());
                    captura.vaciar();
                    Web.flash(req, "mensaje", "Compra registrada (id " + id + "). Sus productos ya suman a la existencia.");
                }
                case "cancelar" -> {
                    compras.cancelar(Web.entero(req.getParameter("id"), 0));
                    Web.flash(req, "mensaje", "Compra cancelada. Su mercancía dejó de sumar a la existencia.");
                }
                default -> { }
            }
        } catch (ValidacionException e) {
            Web.flash(req, "error", e.getMessage());
            Map<String, String> form = new HashMap<>();
            for (String campo : new String[]{"codigo", "cantidad", "costo", "idProveedor", "folio"}) {
                form.put(campo, Web.texto(req.getParameter(campo)));
            }
            Web.flash(req, "form", form);
        }
        resp.sendRedirect(req.getContextPath() + "/compras");
    }

    private static CapturaCompra captura(HttpSession sesion) {
        CapturaCompra c = (CapturaCompra) sesion.getAttribute("captura");
        if (c == null) {
            c = new CapturaCompra();
            sesion.setAttribute("captura", c);
        }
        return c;
    }
}
