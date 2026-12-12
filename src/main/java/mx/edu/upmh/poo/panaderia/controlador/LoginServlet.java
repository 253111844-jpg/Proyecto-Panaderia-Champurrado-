package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.dao.jdbc.UsuarioDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;
import mx.edu.upmh.poo.panaderia.servicio.AutenticacionService;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private AutenticacionService auth;

    @Override
    public void init() {
        auth = new AutenticacionService(new UsuarioDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        // Si ya hay sesión, no tiene caso mostrar el login otra vez.
        HttpSession sesion = req.getSession(false);
        if (sesion != null && sesion.getAttribute("usuario") != null) {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return;
        }
        req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.setCharacterEncoding("UTF-8");
        Optional<Usuario> u;
        try {
            u = auth.autenticar(req.getParameter("usuario"), req.getParameter("clave"));
        } catch (RuntimeException e) {
            // Sin base de datos no se puede validar: mensaje claro en lugar de un error 500.
            log("Fallo al autenticar", e);
            req.setAttribute("error", "No hay conexión con la base de datos. Intenta de nuevo en un momento.");
            req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, resp);
            return;
        }
        if (u.isEmpty()) {
            req.setAttribute("error", "Usuario o contraseña incorrectos.");
            req.getRequestDispatcher("/WEB-INF/vistas/login.jsp").forward(req, resp);
            return;
        }
        HttpSession anterior = req.getSession(false);
        if (anterior != null) {
            anterior.invalidate();   // evita reutilizar una sesión anterior (fijación de sesión)
        }
        req.getSession(true).setAttribute("usuario", u.get());
        resp.sendRedirect(req.getContextPath() + "/menu");
    }
}
