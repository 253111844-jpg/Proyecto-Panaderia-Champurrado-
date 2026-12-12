package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.VentaDAO;
import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.ResultadoVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import mx.edu.upmh.poo.panaderia.modelo.VentaResumen;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Pruebas de servidor (IEEE 829: PS-01, PS-02 y PS-03). Usan un DAO falso en memoria:
 * no necesitan base de datos gracias a la inversión de dependencias.
 */
class VentaServiceTest {

    private static final LineaVenta BOLILLO = new LineaVenta(1, "PB001", "Bolillo", 3, new BigDecimal("3.00"));
    private static final LineaVenta CONCHA = new LineaVenta(41, "PD001", "Concha", 2, new BigDecimal("12.00"));

    private VentaDAOFalso dao;
    private List<Venta> enviadasAlRecibo;
    private VentaService servicio;

    @BeforeEach
    void preparar() {
        dao = new VentaDAOFalso();
        dao.existencias.put(1, 100);
        dao.existencias.put(41, 100);
        enviadasAlRecibo = new ArrayList<>();
        SalidaVenta reciboFalso = new SalidaVenta() {
            public String nombre() { return "Recibo falso"; }
            public void registrar(Venta v) { enviadasAlRecibo.add(v); }
        };
        servicio = new VentaService(dao, List.of(reciboFalso));
    }

    @Test
    @DisplayName("PS-01: total y cambio de una venta")
    void totalYCambio() throws VentaException {
        ResultadoVenta r = servicio.cobrar(7, List.of(BOLILLO, CONCHA), new BigDecimal("50"));

        assertEquals(new BigDecimal("33.00"), r.venta().total());
        assertEquals(new BigDecimal("17.00"), r.venta().cambio());
        assertEquals(5, r.venta().piezas());
        assertEquals("V-000001", r.venta().folio());
        assertEquals(1, dao.ventas.size(), "la venta debe guardarse una vez");
        assertEquals(1, enviadasAlRecibo.size(), "el recibo debe generarse después de guardar");
        assertTrue(r.avisos().isEmpty());
    }

    @Test
    @DisplayName("PS-02: cobro bloqueado por existencia insuficiente")
    void stockInsuficiente() {
        dao.existencias.put(1, 2);   // hay 2 bolillos y se piden 3

        VentaException e = assertThrows(VentaException.class,
                () -> servicio.cobrar(7, List.of(BOLILLO), new BigDecimal("100")));

        assertTrue(e.getMessage().contains("existencia"), e.getMessage());
        assertTrue(dao.ventas.isEmpty(), "no debe guardarse ninguna venta");
        assertTrue(enviadasAlRecibo.isEmpty());
    }

    @Test
    @DisplayName("PS-03: cobro bloqueado porque el efectivo es menor al total")
    void pagoInsuficiente() {
        VentaException e = assertThrows(VentaException.class,
                () -> servicio.cobrar(7, List.of(BOLILLO, CONCHA), new BigDecimal("30.00")));

        assertTrue(e.getMessage().contains("menor al total"), e.getMessage());
        assertTrue(dao.ventas.isEmpty(), "no debe guardarse ninguna venta");
    }

    @Test
    @DisplayName("Si el recibo falla, la venta queda guardada y se avisa")
    void salidaQueFallaNoPierdeLaVenta() throws VentaException {
        SalidaVenta rota = new SalidaVenta() {
            public String nombre() { return "Excel"; }
            public void registrar(Venta v) throws IOException { throw new IOException("archivo abierto"); }
        };
        VentaService conFalla = new VentaService(dao, List.of(rota));

        ResultadoVenta r = conFalla.cobrar(7, List.of(BOLILLO), new BigDecimal("9.00"));

        assertEquals(1, dao.ventas.size());
        assertEquals(new BigDecimal("0.00"), r.venta().cambio());
        assertEquals(List.of("Excel: archivo abierto"), r.avisos());
    }

    @Test
    @DisplayName("Carrito vacío no se cobra")
    void carritoVacio() {
        assertThrows(VentaException.class, () -> servicio.cobrar(7, List.of(), BigDecimal.TEN));
    }

    /** DAO falso: guarda en memoria y usa los precios que recibe. */
    static class VentaDAOFalso implements VentaDAO {
        final Map<Integer, Integer> existencias = new HashMap<>();
        final List<Venta> ventas = new ArrayList<>();

        @Override
        public Map<Integer, Integer> existencias(Collection<Integer> ids) {
            return existencias;
        }

        @Override
        public Venta registrar(int idUsuario, List<LineaVenta> lineas, BigDecimal monto) {
            Venta v = new Venta(ventas.size() + 1, LocalDateTime.of(2026, 12, 11, 7, 30), "Cajero de prueba",
                    Venta.COMPLETADA, monto, List.copyOf(lineas));
            ventas.add(v);
            return v;
        }

        @Override
        public Optional<Venta> buscar(int id) {
            return ventas.stream().filter(v -> v.id() == id).findFirst();
        }

        @Override
        public List<VentaResumen> listar(LocalDate desde, LocalDate hasta) {
            return List.of();
        }

        @Override
        public List<Venta> listarCompletas(LocalDate desde, LocalDate hasta) {
            return ventas;
        }

        @Override
        public boolean cancelar(int id) {
            return false;
        }
    }
}
