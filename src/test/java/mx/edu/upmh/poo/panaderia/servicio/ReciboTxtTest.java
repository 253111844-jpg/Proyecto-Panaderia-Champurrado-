package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.modelo.LineaVenta;
import mx.edu.upmh.poo.panaderia.modelo.Venta;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ReciboTxtTest {

    @Test
    void reciboDe36ColumnasConFolioEfectivoYCambio() {
        Venta v = new Venta(123, LocalDateTime.of(2026, 12, 11, 18, 5), "Ana", Venta.COMPLETADA, new BigDecimal("100.00"),
                List.of(new LineaVenta(1, "PB033", "Pan para hamburguesa con semillas", 2, new BigDecimal("11.70")),
                        new LineaVenta(2, "PD001", "Concha", 1, new BigDecimal("12.00"))));

        String texto = ReciboTxt.texto(v);

        texto.lines().forEach(l -> assertTrue(l.length() <= ReciboTxt.ANCHO, "línea de más de 36: [" + l + "]"));
        assertTrue(texto.contains("Folio: V-000123"));
        assertTrue(texto.contains("Fecha: 11/12/2026 18:05"), "año de cuatro dígitos");
        assertTrue(texto.contains("$35.40"), "total");
        assertTrue(texto.contains("$64.60"), "cambio");
        assertTrue(texto.startsWith(" ") && texto.contains("CHAMPURRADO"));
    }

    @Test
    void reciboCanceladoLlevaMarca() {
        Venta v = new Venta(5, LocalDateTime.of(2026, 12, 11, 9, 0), "Ana", Venta.CANCELADA, null,
                List.of(new LineaVenta(1, "PB001", "Bolillo", 1, new BigDecimal("3.00"))));
        String texto = ReciboTxt.texto(v);
        assertTrue(texto.contains("VENTA CANCELADA"));
        assertFalse(texto.contains("Cambio"), "una venta sin monto recibido no muestra cambio");
    }
}
