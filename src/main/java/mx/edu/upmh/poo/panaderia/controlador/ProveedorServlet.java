package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import mx.edu.upmh.poo.panaderia.dao.jdbc.ProveedorDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Proveedor;
import mx.edu.upmh.poo.panaderia.servicio.ProveedorService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;

import java.io.IOException;

@WebServlet("/proveedores")
public class ProveedorServlet extends HttpServlet {

    private ProveedorService proveedores;

    @Override
    public void init() {
        proveedores = new ProveedorService(new ProveedorDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Web.moverFlash(req);
        req.setAttribute("lista", proveedores.listar(true));
        String editar = req.getParameter("editar");
        if (editar != null) {
            req.setAttribute("editado", proveedores.buscar(Web.entero(editar, 0)).orElse(null));
        }
        req.getRequestDispatcher("/WEB-INF/vistas/proveedores.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        int id = Web.entero(req.getParameter("id"), 0);
        String destino = req.getContextPath() + "/proveedores";
        if ("estado".equals(req.getParameter("accion"))) {
            proveedores.cambiarActivo(id, "true".equals(req.getParameter("activo")));
            Web.flash(req, "mensaje", "Proveedor actualizado.");
        } else {
            try {
                proveedores.guardar(new Proveedor(id, req.getParameter("nombre"), req.getParameter("telefono"),
                        id == 0 || req.getParameter("activo") != null));
                Web.flash(req, "mensaje", id == 0 ? "Proveedor agregado." : "Proveedor actualizado.");
            } catch (ValidacionException e) {
                Web.flash(req, "error", e.getMessage());
                if (id > 0) {
                    destino += "?editar=" + id;
                }
            }
        }
        resp.sendRedirect(destino);
    }
}
