package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.dao.jdbc.CatalogoDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.ProductoFicha;
import mx.edu.upmh.poo.panaderia.servicio.CatalogoService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Optional;

@WebServlet("/productos")
public class ProductoServlet extends HttpServlet {

    private CatalogoService catalogo;

    @Override
    public void init() {
        catalogo = new CatalogoService(new CatalogoDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        req.setAttribute("mensaje", sesion.getAttribute("mensaje"));
        sesion.removeAttribute("mensaje");
        String accion = req.getParameter("accion");
        if ("nuevo".equals(accion)) {
            mostrarFormulario(req, resp, new ProductoFicha(0, 0, "", "", "", BigDecimal.ZERO, BigDecimal.ZERO, 0, true, 0));
            return;
        }
        if ("editar".equals(accion)) {
            Optional<ProductoFicha> p = catalogo.buscar(entero(req.getParameter("id"), 0));
            if (p.isEmpty()) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
                return;
            }
            mostrarFormulario(req, resp, p.get());
            return;
        }
        String q = req.getParameter("q") == null ? "" : req.getParameter("q");
        boolean inactivos = "1".equals(req.getParameter("inactivos"));
        req.setAttribute("productos", catalogo.listar(q, inactivos));
        req.setAttribute("q", q);
        req.setAttribute("inactivos", inactivos);
        req.getRequestDispatcher("/WEB-INF/vistas/productos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession sesion = req.getSession();
        String raiz = req.getContextPath() + "/productos";
        if ("estado".equals(req.getParameter("accion"))) {
            catalogo.cambiarActivo(entero(req.getParameter("id"), 0), "true".equals(req.getParameter("activo")));
            sesion.setAttribute("mensaje", "Producto actualizado.");
            resp.sendRedirect(raiz + "?inactivos=1");
            return;
        }
        ProductoFicha p = leer(req);
        try {
            catalogo.guardar(p);
            if (p.id() == 0) {
                // Un producto nuevo tiene existencia 0: se lleva al inventario para registrar el ajuste inicial.
                String codigo = p.codigo().trim().toUpperCase();
                sesion.setAttribute("mensaje", "Producto " + codigo + " creado. Registra su existencia inicial con un ajuste.");
                resp.sendRedirect(req.getContextPath() + "/inventario?tipo=AJUSTE&observacion="
                        + Web.url("Inventario inicial") + "&codigo=" + Web.url(codigo));
                return;
            }
            sesion.setAttribute("mensaje", "Producto guardado.");
            resp.sendRedirect(raiz);
        } catch (ValidacionException e) {
            req.setAttribute("error", e.getMessage());
            mostrarFormulario(req, resp, p);
        }
    }

    private void mostrarFormulario(HttpServletRequest req, HttpServletResponse resp, ProductoFicha p)
            throws ServletException, IOException {
        req.setAttribute("p", p);
        req.setAttribute("categorias", catalogo.categorias());
        req.getRequestDispatcher("/WEB-INF/vistas/producto-form.jsp").forward(req, resp);
    }

    /** Lee el formulario sin fallar: un número inválido queda como null/-1 y lo reporta el servicio. */
    private ProductoFicha leer(HttpServletRequest req) {
        String costo = req.getParameter("costo");
        return new ProductoFicha(entero(req.getParameter("id"), 0), entero(req.getParameter("idCategoria"), 0), "",
                req.getParameter("codigo"), req.getParameter("nombre"), decimal(req.getParameter("precio")),
                decimal(costo == null || costo.isBlank() ? "0" : costo),
                entero(req.getParameter("stockMinimo"), -1), req.getParameter("activo") != null, 0);
    }

    private static int entero(String texto, int porDefecto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (RuntimeException e) {
            return porDefecto;
        }
    }

    private static BigDecimal decimal(String texto) {
        try {
            return new BigDecimal(texto.trim().replace(",", "."));
        } catch (RuntimeException e) {
            return null;
        }
    }
}