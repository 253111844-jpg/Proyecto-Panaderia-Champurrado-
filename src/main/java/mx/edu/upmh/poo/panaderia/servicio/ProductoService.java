package mx.edu.upmh.poo.panaderia.servicio;

import mx.edu.upmh.poo.panaderia.dao.ProductoDAO;
import mx.edu.upmh.poo.panaderia.modelo.Producto;

import java.text.Normalizer;
import java.util.*;

public class ProductoService {

    private final ProductoDAO dao;

    public ProductoService(ProductoDAO dao) {
        this.dao = dao;
    }

    /** Productos con existencia, agrupados por categoría y limitados por categoría. */
    public Map<String, List<Producto>> catalogoPublico(int maxPorCategoria) {
        Map<String, List<Producto>> catalogo = new LinkedHashMap<>();
        for (Producto p : dao.listarActivos()) {
            if (p.stock() <= 0) {
                continue;
            }
            List<Producto> lista = catalogo.computeIfAbsent(p.categoria(), k -> new ArrayList<>());
            if (lista.size() < maxPorCategoria) {
                lista.add(p);
            }
        }
        return catalogo;
    }

    /** Búsqueda del punto de venta por código o nombre, sin distinguir mayúsculas ni acentos. */
    public List<Producto> buscar(String texto, int maximo) {
        String q = normalizar(texto);
        if (q.isEmpty()) {
            return List.of();
        }
        return dao.listarActivos().stream()
                .filter(p -> normalizar(p.codigo()).contains(q) || normalizar(p.nombre()).contains(q))
                .limit(maximo)
                .toList();
    }

    /** Todos los productos activos (para las listas de códigos de los formularios). */
    public List<Producto> buscarTodos() {
        return dao.listarActivos();
    }

    public Optional<Producto> porCodigo(String codigo) {
        return codigo == null || codigo.isBlank() ? Optional.empty()
                : dao.buscarActivoPorCodigo(codigo.trim().toUpperCase());
    }

    public Optional<Producto> porId(int id) {
        return dao.buscarActivo(id);
    }

    private static String normalizar(String t) {
        if (t == null) {
            return "";
        }
        String sinAcentos = Normalizer.normalize(t.trim(), Normalizer.Form.NFD).replaceAll("\\p{M}", "");
        return sinAcentos.toLowerCase(Locale.ROOT);
    }
}
