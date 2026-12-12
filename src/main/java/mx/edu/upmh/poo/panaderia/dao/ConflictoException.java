package mx.edu.upmh.poo.panaderia.dao;

/**
 * Un dato cambió entre que el usuario lo vio y la transacción lo bloqueó (existencia, precio, producto inactivo).
 * El mensaje se muestra al usuario; la transacción ya se revirtió.
 */
public class ConflictoException extends Exception {
    public ConflictoException(String mensaje) {
        super(mensaje);
    }
}
