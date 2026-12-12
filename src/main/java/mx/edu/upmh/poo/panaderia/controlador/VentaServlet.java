package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ProductoDAOJdbc;
import mx.edu.upmh.poo.panaderia.dao.jdbc.VentaDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Carrito;
import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.Producto;
import mx.edu.upmh.poo.panaderia.modelo.ResultadoVenta;
import mx.edu.upmh.poo.panaderia.servicio.ProductoService;
import mx.edu.upmh.poo.panaderia.servicio.ReciboTxt;
import mx.edu.upmh.poo.panaderia.servicio.RegistroVentasExcel;
import mx.edu.upmh.poo.panaderia.servicio.VentaException;
import mx.edu.upmh.poo.panaderia.servicio.VentaService;
import mx.edu.upmh.poo.panaderia.util.Formatos;
import mx.edu.upmh.poo.panaderia.util.Rutas;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/** Punto de venta: carrito en la sesión y cobro. Precio y existencia siempre se leen de la base. */
@WebServlet("/ventas")
public class VentaServlet extends HttpServlet {

    private static final int MAX_CANTIDAD = 999;
    private ProductoService productos;
    private VentaService ventas;

    @Override
    public void init() {
        productos = new ProductoService(new ProductoDAOJdbc());
        ventas = new VentaService(new VentaDAOJdbc(),
                List.of(new ReciboTxt(Rutas.recibos()), new RegistroVentasExcel(Rutas.registroVentas())));
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.moverFlash(req, "avisos", "ultimaId");
        req.setAttribute("carrito", carrito(req.getSession()));
        String q = Web.texto(req.getParameter("q"));
        req.setAttribute("q", q);
        try {
            req.setAttribute("resultados", productos.buscar(q, 30));
        } catch (IllegalStateException e) {
            log("No se pudo buscar productos", e);
            req.setAttribute("error", "No hay conexión con la base de datos.");
        }
        req.getRequestDispatcher("/WEB-INF/vistas/pos.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession sesion = req.getSession();
        Carrito carrito = carrito(sesion);
        String q = Web.texto(req.getParameter("q"));
        try {
            switch (String.valueOf(req.getParameter("accion"))) {
                case "agregar" -> agregar(req, carrito);
                case "quitar" -> carrito.quitar(Web.entero(req.getParameter("id"), 0));
                case "vaciar" -> carrito.vaciar();
                case "cobrar" -> {
                    cobrar(req, carrito);
                    q = "";
                }
                default -> { }
            }
        } catch (VentaException e) {
            Web.flash(req, "error", e.getMessage());
        } catch (IllegalStateException e) {
            log("Error de base de datos en el punto de venta", e);
            Web.flash(req, "error", "No hay conexión con la base de datos. Intenta de nuevo.");
        }
        resp.sendRedirect(req.getContextPath() + "/ventas" + (q.isEmpty() ? "" : "?q=" + Web.url(q)));
    }

    /** Agrega por código (lector o teclado) o por id (botón de la búsqueda). Cantidad negativa = restar. */
    private void agregar(HttpServletRequest req, Carrito carrito) throws VentaException {
        Integer cantidad = Web.entero(Web.texto(req.getParameter("cantidad")).isEmpty() ? "1" : req.getParameter("cantidad"));
        if (cantidad == null || cantidad == 0 || Math.abs(cantidad) > MAX_CANTIDAD) {
            throw new VentaException("La cantidad debe ser un entero entre 1 y " + MAX_CANTIDAD + ".");
        }
        String codigo = Web.texto(req.getParameter("codigo"));
        Optional<Producto> p = codigo.isEmpty()
                ? productos.porId(Web.entero(req.getParameter("id"), 0))
                : productos.porCodigo(codigo);
        if (p.isEmpty()) {
            throw new VentaException(codigo.isEmpty() ? "El producto ya no está a la venta."
                    : "No hay un producto activo con el código " + codigo + ".");
        }
        int enCarrito = carrito.getLineas().stream().filter(l -> l.idProducto() == p.get().id())
                .mapToInt(LineaVenta::cantidad).sum();
        if (cantidad > 0 && enCarrito + cantidad > p.get().stock()) {
            throw new VentaException("Solo hay " + p.get().stock() + " de " + p.get().nombre() + ".");
        }
        carrito.agregar(p.get(), cantidad);
    }

    private void cobrar(HttpServletRequest req, Carrito carrito) throws VentaException {
        BigDecimal monto = Web.decimal(req.getParameter("monto"));
        if (monto == null) {
            throw new VentaException("Captura el efectivo recibido.");
        }
        ResultadoVenta r = ventas.cobrar(Web.usuario(req).id(), carrito.getLineas(), monto);
        carrito.vaciar();
        Web.flash(req, "mensaje", "Venta " + r.venta().folio() + " registrada. Total "
                + Formatos.dinero(r.venta().total()) + ", cambio " + Formatos.dinero(r.venta().cambio()) + ".");
        Web.flash(req, "ultimaId", r.venta().id());
        if (!r.avisos().isEmpty()) {
            Web.flash(req, "avisos", r.avisos());
        }
    }

    private static Carrito carrito(HttpSession sesion) {
        Carrito c = (Carrito) sesion.getAttribute("carrito");
        if (c == null) {
            c = new Carrito();
            sesion.setAttribute("carrito", c);
        }
        return c;
    }
}
