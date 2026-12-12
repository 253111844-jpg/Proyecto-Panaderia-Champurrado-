package mx.edu.upmh.poo.panaderia.modelo;

/** Producción y merma llevan cantidad positiva (la merma resta); el ajuste lleva signo. */
public enum TipoMovimiento {
    PRODUCCION("Producción"), MERMA("Merma"), AJUSTE("Ajuste");

    private final String etiqueta;

    TipoMovimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String etiqueta() {
        return etiqueta;
    }
}
