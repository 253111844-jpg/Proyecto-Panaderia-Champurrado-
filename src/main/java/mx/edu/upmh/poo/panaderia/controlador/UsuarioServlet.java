package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.dao.jdbc.UsuarioDAOJdbc;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;
import mx.edu.upmh.poo.panaderia.servicio.UsuarioService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;

import java.io.IOException;
import java.util.Optional;

@WebServlet("/usuarios")
public class UsuarioServlet extends HttpServlet {

    private UsuarioService usuarios;

    @Override
    public void init() {
        usuarios = new UsuarioService(new UsuarioDAOJdbc());
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession sesion = req.getSession();
        for (String clave : new String[]{"mensaje", "error"}) {
            req.setAttribute(clave, sesion.getAttribute(clave));
            sesion.removeAttribute(clave);
        }
        req.setAttribute("lista", usuarios.listar());
        String editar = req.getParameter("editar");
        if (editar != null) {
            req.setAttribute("editado", usuarios.buscar(entero(editar)).orElse(null));
        }
        req.getRequestDispatcher("/WEB-INF/vistas/usuarios.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        req.setCharacterEncoding("UTF-8");
        HttpSession sesion = req.getSession();
        int id = entero(req.getParameter("id"));
        String destino = req.getContextPath() + "/usuarios";
        try {
            switch (String.valueOf(req.getParameter("accion"))) {
                case "crear" -> {
                    usuarios.crear(req.getParameter("nombre"), req.getParameter("usuario"),
                            req.getParameter("clave"), rol(req.getParameter("rol")));
                    sesion.setAttribute("mensaje", "Usuario creado.");
                }
                case "actualizar" -> {
                    usuarios.actualizar(id, req.getParameter("nombre"), rol(req.getParameter("rol")),
                            req.getParameter("activo") != null);
                    sesion.setAttribute("mensaje", "Usuario actualizado.");
                    if (refrescarSesionPropia(req, resp, sesion, id)) {
                        return;
                    }
                }
                case "clave" -> {
                    usuarios.cambiarClave(id, req.getParameter("clave"));
                    sesion.setAttribute("mensaje", "Contraseña actualizada.");
                }
                default -> { }
            }
        } catch (ValidacionException e) {
            sesion.setAttribute("error", e.getMessage());
            if (id > 0) {
                destino += "?editar=" + id;
            }
        }
        resp.sendRedirect(destino);
    }

    /**
     * Si el admin se editó a sí mismo, la sesión debe reflejar el cambio.
     * Devuelve true si ya redirigió (se desactivó o dejó de ser ADMIN).
     */
    private boolean refrescarSesionPropia(HttpServletRequest req, HttpServletResponse resp,
                                          HttpSession sesion, int id) throws IOException {
        Usuario actual = (Usuario) sesion.getAttribute("usuario");
        if (actual == null || actual.id() != id) {
            return false;
        }
        Optional<Usuario> nuevo = usuarios.buscar(id);
        if (nuevo.isEmpty() || !nuevo.get().activo()) {
            sesion.invalidate();
            resp.sendRedirect(req.getContextPath() + "/login");
            return true;
        }
        sesion.setAttribute("usuario", nuevo.get());
        if (nuevo.get().rol() != Rol.ADMIN) {
            resp.sendRedirect(req.getContextPath() + "/menu");
            return true;
        }
        return false;
    }

    private static Rol rol(String texto) {
        try {
            return Rol.valueOf(texto);
        } catch (RuntimeException e) {
            return null;
        }
    }

    private static int entero(String texto) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (RuntimeException e) {
            return 0;
        }
    }
}
