package mx.edu.upmh.poo.panaderia.dao;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Acceso a la base MySQL en línea. Singleton con pool de conexiones.
 * Los datos de conexión salen de las variables de entorno DB_URL, DB_USER y DB_PASSWORD
 * o, en desarrollo, de db.properties. Nunca van escritos en el código.
 */
public final class ConexionBD {

    private static ConexionBD instancia;
    private final HikariDataSource origen;

    private ConexionBD() {
        Properties archivo = cargarArchivo();
        HikariConfig cfg = new HikariConfig();
        cfg.setJdbcUrl(leer("DB_URL", "db.url", archivo));
        cfg.setUsername(leer("DB_USER", "db.user", archivo));
        cfg.setPassword(leer("DB_PASSWORD", "db.password", archivo));
        cfg.setPoolName("panaderia");
        // En Tomcat el driver vive dentro del WAR y DriverManager no lo registra solo: se indica la clase.
        cfg.setDriverClassName("com.mysql.cj.jdbc.Driver");
        cfg.setMaximumPoolSize(5);          // los planes gratuitos limitan las conexiones
        cfg.setMinimumIdle(1);
        cfg.setConnectionTimeout(10_000);   // la red puede tardar más que una base local
        cfg.setKeepaliveTime(120_000);      // evita que el servidor cierre conexiones inactivas
        cfg.setMaxLifetime(600_000);
        cfg.setIdleTimeout(300_000);
        // Hora de Hidalgo (UTC-6 todo el año): los DEFAULT CURRENT_TIMESTAMP salen en hora local.
        cfg.setConnectionInitSql("SET time_zone = '-06:00'");
        origen = new HikariDataSource(cfg);
    }

    public static synchronized ConexionBD getInstancia() {
        if (instancia == null) {
            instancia = new ConexionBD();
        }
        return instancia;
    }

    public Connection getConnection() throws SQLException {
        return origen.getConnection();
    }

    /** Cierra el pool solo si llegó a crearse (si la configuración falló, no hay nada que cerrar). */
    public static synchronized void cerrarSiExiste() {
        if (instancia != null) {
            instancia.cerrar();
            instancia = null;
        }
    }

    /** Se llama al detener la aplicación para liberar las conexiones. */
    public void cerrar() {
        origen.close();
    }

    private static String leer(String variable, String clave, Properties archivo) {
        String valor = System.getenv(variable);
        if (valor == null || valor.isBlank()) {
            valor = archivo.getProperty(clave);
        }
        if (valor == null || valor.isBlank()) {
            throw new IllegalStateException(
                    "Falta configurar " + variable + " (o " + clave + " en db.properties)");
        }
        return valor;
    }

    private static Properties cargarArchivo() {
        Properties p = new Properties();
        try (InputStream in = ConexionBD.class.getResourceAsStream("/db.properties")) {
            if (in != null) {
                p.load(in);
            }
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer db.properties", e);
        }
        return p;
    }
}
