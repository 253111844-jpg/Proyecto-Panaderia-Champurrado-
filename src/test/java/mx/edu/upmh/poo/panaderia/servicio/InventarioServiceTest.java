package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.MovimientoDAO;
import mx.edu.upmh.poo.panaderia.dao.ProductoDAO;
import mx.edu.upmh.poo.panaderia.modelo.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

class InventarioServiceTest {

    private static final Producto BOLILLO = new Producto(1, "PB001", "Bolillo", "Pan blanco", new BigDecimal("3.00"), 10);
    private static final Usuario ADMIN = new Usuario(1, "Admin", "admin", "x", Rol.ADMIN, true);
    private static final Usuario PANADERO = new Usuario(2, "Panadero", "pan", "x", Rol.PANADERO, true);

    private final List<String> registrados = new ArrayList<>();
    private final InventarioService servicio = new InventarioService(new MovimientoDAO() {
        public int registrar(int idProducto, int idUsuario, TipoMovimiento tipo, int cantidad, String obs) {
            registrados.add(tipo + ":" + cantidad);
            return registrados.size();
        }
        public int existencia(int idProducto) { return 10; }
        public List<Movimiento> listar(LocalDate desde, LocalDate hasta) { return List.of(); }
    }, new ProductoDAO() {
        public List<Producto> listarActivos() { return List.of(BOLILLO); }
        public Optional<Producto> buscarActivoPorCodigo(String c) { return "PB001".equals(c) ? Optional.of(BOLILLO) : Optional.empty(); }
        public Optional<Producto> buscarActivo(int id) { return Optional.of(BOLILLO); }
    });

    @Test
    void produccionDelPanadero() throws ValidacionException {
        servicio.registrar(PANADERO, TipoMovimiento.PRODUCCION, "pb001", 24, "Tanda de la mañana");
        assertEquals(List.of("PRODUCCION:24"), registrados);
    }

    @Test
    void mermaMayorQueLaExistencia() {
        assertThrows(ValidacionException.class, () -> servicio.registrar(ADMIN, TipoMovimiento.MERMA, "PB001", 11, ""));
        assertTrue(registrados.isEmpty());
    }

    @Test
    void ajusteExigeMotivoYSoloAdmin() {
        assertThrows(ValidacionException.class, () -> servicio.registrar(ADMIN, TipoMovimiento.AJUSTE, "PB001", -2, ""));
        assertThrows(ValidacionException.class,
                () -> servicio.registrar(PANADERO, TipoMovimiento.AJUSTE, "PB001", -2, "conteo físico"));
        assertThrows(ValidacionException.class,
                () -> servicio.registrar(ADMIN, TipoMovimiento.AJUSTE, "PB001", -11, "conteo físico"));
        assertTrue(registrados.isEmpty());
    }
}
