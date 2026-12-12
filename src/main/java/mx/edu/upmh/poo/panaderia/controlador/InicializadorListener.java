package mx.edu.upmh.poo.panaderia.controlador;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import mx.edu.upmh.poo.panaderia.dao.ConexionBD;
import mx.edu.upmh.poo.panaderia.dao.jdbc.UsuarioDAOJdbc;
import mx.edu.upmh.poo.panaderia.servicio.AutenticacionService;
import mx.edu.upmh.poo.panaderia.servicio.ValidacionException;
import mx.edu.upmh.poo.panaderia.util.Negocio;

/** Crea el administrador inicial con la variable ADMIN_PASSWORD y cierra el pool al detener la aplicación. */
@WebListener
public class InicializadorListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent e) {
        ServletContext ctx = e.getServletContext();
        ctx.setAttribute("negocio", Negocio.NOMBRE);   // nombre comercial para todas las vistas
        String clave = System.getenv("ADMIN_PASSWORD");
        if (clave == null || clave.isBlank()) {
            ctx.log("ADMIN_PASSWORD no está definida: no se intenta crear el administrador inicial.");
            return;
        }
        try {
            boolean creado = new AutenticacionService(new UsuarioDAOJdbc()).crearAdministradorInicial(clave);
            ctx.log(creado ? "Usuario admin creado. Ya puedes quitar ADMIN_PASSWORD del entorno."
                           : "Ya existen usuarios activos: no se creó el admin. ADMIN_PASSWORD ya no hace falta.");
        } catch (ValidacionException ex) {
            ctx.log("No se creó el administrador inicial: " + ex.getMessage());
        } catch (RuntimeException ex) {
            // La aplicación arranca aunque la base no responda; el motivo queda en el registro de Tomcat.
            ctx.log("No se pudo crear el administrador inicial. "
                    + "Revisa DB_URL, DB_USER, DB_PASSWORD, SSL y la lista de IP permitidas.", ex);
        }
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        ConexionBD.cerrarSiExiste();
    }
}
