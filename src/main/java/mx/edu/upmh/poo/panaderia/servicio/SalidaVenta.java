package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.modelo.Venta;

import java.io.IOException;

/**
 * Punto de extensión: lo que pasa después de guardar una venta (recibo, Excel...).
 * Si una salida falla, la venta ya está guardada y solo se avisa.
 */
public interface SalidaVenta {

    /** Nombre corto para los avisos, por ejemplo "Recibo .txt". */
    String nombre();

    void registrar(Venta venta) throws IOException;

    /** Se llama cuando la venta pasa a CANCELADA; recibe la venta ya cancelada. */
    default void cancelada(Venta venta) throws IOException { }
}
