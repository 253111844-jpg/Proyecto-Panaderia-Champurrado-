package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import mx.edu.upmh.poo.panaderia.modelo.Usuario;

import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

/** Ayudantes de los servlets: lectura de parámetros y mensajes de una sola vez (patrón PRG). */
final class Web {
    private Web() { }

    /** Entero del formulario, o null si no es un número. */
    static Integer entero(String texto) {
        try {
            return Integer.valueOf(texto.trim());
        } catch (RuntimeException e) {
            return null;
        }
    }

    static int entero(String texto, int porDefecto) {
        Integer v = entero(texto);
        return v == null ? porDefecto : v;
    }

    /** Decimal del formulario ("$ 1,234.50" o "12,5"), o null si no es un número. */
    static BigDecimal decimal(String texto) {
        try {
            String limpio = texto.trim().replace("$", "").replace(" ", "");
            // Una sola coma sin punto se toma como separador decimal; con punto, la coma es de miles.
            limpio = limpio.contains(".") ? limpio.replace(",", "") : limpio.replace(",", ".");
            return new BigDecimal(limpio);
        } catch (RuntimeException e) {
            return null;
        }
    }

    static Usuario usuario(HttpServletRequest req) {
        HttpSession s = req.getSession(false);
        return s == null ? null : (Usuario) s.getAttribute("usuario");
    }

    /** Guarda un mensaje en la sesión para mostrarlo después de la redirección. */
    static void flash(HttpServletRequest req, String clave, Object valor) {
        req.getSession().setAttribute(clave, valor);
    }

    /** Pasa los mensajes de una sola vez de la sesión a la petición y los quita de la sesión. */
    static void moverFlash(HttpServletRequest req, String... extras) {
        HttpSession s = req.getSession();
        for (String clave : new String[]{"mensaje", "error"}) {
            req.setAttribute(clave, s.getAttribute(clave));
            s.removeAttribute(clave);
        }
        for (String clave : extras) {
            req.setAttribute(clave, s.getAttribute(clave));
            s.removeAttribute(clave);
        }
    }

    static String url(String texto) {
        return URLEncoder.encode(texto == null ? "" : texto, StandardCharsets.UTF_8);
    }

    static String texto(String valor) {
        return valor == null ? "" : valor.trim();
    }
}
