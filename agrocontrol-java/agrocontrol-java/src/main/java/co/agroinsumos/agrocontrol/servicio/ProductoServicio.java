package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.BaseDatos;
import co.agroinsumos.agrocontrol.datos.Persistencia;
import co.agroinsumos.agrocontrol.modelo.Producto;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Registro, consulta, edición e inactivación de productos.
 */
public class ProductoServicio {

    private final BaseDatos bd;
    private final Persistencia persistencia;

    /**
     * Crea el servicio.
     *
     * @param bd           base de datos
     * @param persistencia almacenamiento
     */
    public ProductoServicio(BaseDatos bd, Persistencia persistencia) {
        this.bd = bd;
        this.persistencia = persistencia;
    }

    /**
     * Lista los productos que coinciden con los filtros.
     *
     * @param texto     texto a buscar en código o descripción (vacío para todos)
     * @param categoria categoría exacta (vacío para todas)
     * @return productos filtrados
     */
    public List<Producto> buscar(String texto, String categoria) {
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        return bd.getProductos().stream()
                .filter(p -> buscado.isEmpty()
                        || p.getCodigo().toLowerCase(Locale.ROOT).contains(buscado)
                        || p.getDescripcion().toLowerCase(Locale.ROOT).contains(buscado))
                .filter(p -> categoria.isEmpty() || p.getCategoria().equals(categoria))
                .collect(Collectors.toList());
    }

    /**
     * Devuelve los productos activos, que son los que se pueden pedir.
     *
     * @return productos activos
     */
    public List<Producto> activos() {
        return bd.getProductos().stream().filter(Producto::isActivo).collect(Collectors.toList());
    }

    /**
     * Crea o actualiza un producto.
     *
     * @param id          id a editar, o 0 para crear uno nuevo
     * @param codigo      código único
     * @param descripcion descripción
     * @param categoria   categoría
     * @param unidad      unidad de medida
     * @param precio      precio (mayor que cero)
     * @param stockMinimo stock mínimo (cero o más)
     * @param activo      si el producto está activo
     * @return producto guardado
     * @throws ReglaNegocioException si los datos no son válidos o el código está repetido
     */
    public Producto guardar(int id, String codigo, String descripcion, String categoria, String unidad,
                            double precio, int stockMinimo, boolean activo) {
        String codigoLimpio = codigo.trim().toUpperCase(Locale.ROOT);
        String descripcionLimpia = descripcion.trim();
        if (codigoLimpio.isEmpty() || descripcionLimpia.isEmpty()) {
            throw new ReglaNegocioException("El código y la descripción son obligatorios");
        }
        if (precio <= 0 || stockMinimo < 0) {
            throw new ReglaNegocioException("El precio debe ser mayor que cero y el stock mínimo no puede ser negativo");
        }
        boolean repetido = bd.getProductos().stream()
                .anyMatch(p -> p.getCodigo().equalsIgnoreCase(codigoLimpio) && p.getId() != id);
        if (repetido) {
            throw new ReglaNegocioException(String.format("Ya existe un producto con el código %s", codigoLimpio));
        }
        Producto producto;
        if (id > 0) {
            producto = bd.producto(id).orElseThrow(() -> new ReglaNegocioException("El producto no existe"));
            producto.actualizar(codigoLimpio, descripcionLimpia, categoria, unidad, precio, stockMinimo, activo);
        } else {
            producto = new Producto(BaseDatos.siguienteId(bd.getProductos()), codigoLimpio, descripcionLimpia,
                    categoria, unidad, precio, stockMinimo);
            bd.getProductos().add(producto);
        }
        persistencia.guardar(bd);
        return producto;
    }
}
