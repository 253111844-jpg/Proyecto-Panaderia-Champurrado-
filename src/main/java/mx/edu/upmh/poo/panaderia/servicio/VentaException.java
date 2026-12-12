package mx.edu.upmh.poo.panaderia.servicio;

/** El cobro no se puede hacer (stock, pago, carrito); el mensaje se muestra al cajero. */
public class VentaException extends Exception {
    public VentaException(String mensaje) {
        super(mensaje);
    }
}
