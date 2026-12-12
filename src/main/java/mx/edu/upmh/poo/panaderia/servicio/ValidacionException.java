package mx.edu.upmh.poo.panaderia.servicio;

/** Dato inválido o regla de negocio incumplida; el mensaje se muestra al usuario. */
public class ValidacionException extends Exception {
    public ValidacionException(String mensaje) {
        super(mensaje);
    }
}