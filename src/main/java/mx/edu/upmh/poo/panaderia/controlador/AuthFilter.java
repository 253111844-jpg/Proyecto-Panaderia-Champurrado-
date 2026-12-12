package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.modelo.Rol;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.io.IOException;
import java.util.Map;
import java.util.Set;

/**
 * Filtra TODAS las rutas. Solo las públicas pasan sin sesión; el resto exige sesión y rol.
 * Una ruta que no esté en PERMISOS queda solo para ADMIN (productos, usuarios, historial, compras,
 * proveedores, reportes), así una pantalla nueva nunca queda abierta por olvido.
 */
@WebFilter("/*")
public class AuthFilter implements Filter {

    private static final Set<String> PUBLICAS = Set.of("", "/", "/inicio", "/login", "/logout", "/favicon.ico");
    private static final Set<Rol> SOLO_ADMIN = Set.of(Rol.ADMIN);
    private static final Map<String, Set<Rol>> PERMISOS = Map.of(
            "/menu", Set.of(Rol.values()),
            "/ventas", Set.of(Rol.ADMIN, Rol.CAJERO),
            "/recibo", Set.of(Rol.ADMIN, Rol.CAJERO),
            "/inventario", Set.of(Rol.ADMIN, Rol.PANADERO));

    @Override
    public void doFilter(ServletRequest rq, ServletResponse rs, FilterChain cadena)
            throws IOException, ServletException {
        HttpServletRequest req = (HttpServletRequest) rq;
        HttpServletResponse resp = (HttpServletResponse) rs;
        String ruta = req.getServletPath();
        if (PUBLICAS.contains(ruta) || ruta.startsWith("/static/")) {
            cadena.doFilter(rq, rs);
            return;
        }
        HttpSession sesion = req.getSession(false);
        Usuario u = sesion == null ? null : (Usuario) sesion.getAttribute("usuario");
        if (u == null) {
            resp.sendRedirect(req.getContextPath() + "/login");
            return;
        }
        if (!PERMISOS.getOrDefault(ruta, SOLO_ADMIN).contains(u.rol())) {
            resp.sendError(HttpServletResponse.SC_FORBIDDEN, "No tienes permiso para esta sección.");
            return;
        }
        // Páginas con datos internos: que el botón "atrás" no las muestre después de cerrar sesión.
        resp.setHeader("Cache-Control", "no-store");
        cadena.doFilter(rq, rs);
    }
}
