package mx.edu.upmh.poo.panaderia.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/** Ayudante JDBC: ejecuta consultas y cambios con parámetros, cierra recursos y maneja transacciones. */
public final class Sql {
    private Sql() { }

    @FunctionalInterface
    public interface Mapeador<T> {
        T mapear(ResultSet rs) throws SQLException;
    }

    /** Trabajo que corre dentro de una transacción con la conexión recibida. */
    @FunctionalInterface
    public interface Trabajo<T> {
        T ejecutar(Connection c) throws SQLException, ConflictoException;
    }

    public static <T> List<T> consultar(String sql, Mapeador<T> mapeador, Object... params) {
        try (Connection c = ConexionBD.getInstancia().getConnection()) {
            return consultar(c, sql, mapeador, params);
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos", e);
        }
    }

    /** INSERT, UPDATE o DELETE. Devuelve las filas afectadas. */
    public static int actualizar(String sql, Object... params) {
        try (Connection c = ConexionBD.getInstancia().getConnection()) {
            return actualizar(c, sql, params);
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos", e);
        }
    }

    /** INSERT que devuelve el id generado. */
    public static int insertar(String sql, Object... params) {
        try (Connection c = ConexionBD.getInstancia().getConnection()) {
            return insertar(c, sql, params);
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos", e);
        }
    }

    // Versiones que usan una conexión ya abierta (para trabajar dentro de una transacción).

    public static <T> List<T> consultar(Connection c, String sql, Mapeador<T> mapeador, Object... params)
            throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            asignar(ps, params);
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapeador.mapear(rs));
                }
                return lista;
            }
        }
    }

    public static int actualizar(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            asignar(ps, params);
            return ps.executeUpdate();
        }
    }

    public static int insertar(Connection c, String sql, Object... params) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            asignar(ps, params);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (!rs.next()) {
                    throw new SQLException("La base no devolvió el id generado");
                }
                return rs.getInt(1);
            }
        }
    }

    /**
     * Ejecuta el trabajo en una transacción: COMMIT si termina bien, ROLLBACK ante cualquier error.
     * Los conflictos de negocio se propagan como ConflictoException; los de SQL, como IllegalStateException.
     */
    public static <T> T transaccion(Trabajo<T> trabajo) throws ConflictoException {
        try (Connection c = ConexionBD.getInstancia().getConnection()) {
            c.setAutoCommit(false);
            try {
                T resultado = trabajo.ejecutar(c);
                c.commit();
                return resultado;
            } catch (SQLException | ConflictoException | RuntimeException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);   // la conexión vuelve al pool como estaba
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error de base de datos", e);
        }
    }

    /** Indica si el error vino de un valor repetido en una columna UNIQUE. */
    public static boolean esDuplicado(RuntimeException e) {
        return e.getCause() instanceof SQLIntegrityConstraintViolationException;
    }

    /** "?, ?, ?" para una lista IN de n elementos. */
    public static String marcas(int n) {
        return String.join(", ", java.util.Collections.nCopies(n, "?"));
    }

    private static void asignar(PreparedStatement ps, Object[] params) throws SQLException {
        for (int i = 0; i < params.length; i++) {
            ps.setObject(i + 1, params[i]);
        }
    }
}
