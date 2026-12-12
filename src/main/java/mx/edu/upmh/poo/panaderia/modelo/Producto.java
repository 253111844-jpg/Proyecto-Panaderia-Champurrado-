package mx.edu.upmh.poo.panaderia.modelo;

import java.math.BigDecimal;

/** Producto con su existencia calculada (v_stock_productos). */
public record Producto(int id, String codigo, String nombre, String categoria, BigDecimal precio, int stock) { }
