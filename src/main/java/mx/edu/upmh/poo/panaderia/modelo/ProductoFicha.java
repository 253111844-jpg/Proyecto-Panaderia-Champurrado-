package mx.edu.upmh.poo.panaderia.modelo;

import java.math.BigDecimal;

/** Producto completo para administrar el catálogo. El stock se calcula en la vista v_stock_productos. */
public record ProductoFicha(int id, int idCategoria, String categoria, String codigo, String nombre,
                            BigDecimal precio, BigDecimal costo, int stockMinimo, boolean activo, int stock) {
    public boolean stockBajo() {
        return activo && stock <= stockMinimo;
    }
}