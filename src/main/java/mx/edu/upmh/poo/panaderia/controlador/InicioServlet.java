package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ProductoDAOJdbc;
import mx.edu.upmh.poo.panaderia.servicio.ProductoService;

import java.io.IOException;
import java.util.Map;

/** Página pública. La ruta "" es el contexto raíz y no sustituye al servlet de archivos estáticos. */
@WebServlet(urlPatterns = {"", "/inicio"})
public class InicioServlet extends HttpServlet {

    private ProductoService productos;

    @Override
    public void init() {
        productos = new ProductoService(new ProductoDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        try {
            req.setAttribute("catalogo", productos.catalogoPublico(6));
        } catch (RuntimeException e) {
            // Cubre también el fallo al crear el pool (HikariPool.PoolInitializationException), que no es IllegalStateException.
            log("No se pudo leer el catálogo", e);
            req.setAttribute("catalogo", Map.of());
        }
        req.getRequestDispatcher("/WEB-INF/vistas/index.jsp").forward(req, resp);
    }
}
