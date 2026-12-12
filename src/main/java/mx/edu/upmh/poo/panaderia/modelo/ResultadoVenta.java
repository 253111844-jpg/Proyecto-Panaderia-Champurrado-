package mx.edu.upmh.poo.panaderia.modelo;

import java.util.List;

/** Venta ya guardada más los avisos de las salidas (recibo, Excel) que fallaron. */
public record ResultadoVenta(Venta venta, List<String> avisos) { }
