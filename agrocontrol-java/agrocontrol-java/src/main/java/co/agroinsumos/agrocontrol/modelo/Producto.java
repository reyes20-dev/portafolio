package co.agroinsumos.agrocontrol.modelo;

/**
 * Producto del catálogo de la distribuidora. Las existencias no se guardan
 * aquí: se calculan a partir de los movimientos de inventario.
 */
public class Producto extends Entidad {

    private static final long serialVersionUID = 1L;

    private String codigo;
    private String descripcion;
    private String categoria;
    private String unidad;
    private double precio;
    private int stockMinimo;
    private boolean activo;

    /**
     * Crea un producto.
     *
     * @param id          identificador
     * @param codigo      código único (por ejemplo FER-001)
     * @param descripcion descripción comercial
     * @param categoria   categoría del catálogo
     * @param unidad      unidad de medida
     * @param precio      precio de venta en pesos
     * @param stockMinimo cantidad a partir de la cual se genera alerta
     */
    public Producto(int id, String codigo, String descripcion, String categoria, String unidad,
                    double precio, int stockMinimo) {
        super(id);
        this.codigo = codigo;
        this.descripcion = descripcion;
        this.categoria = categoria;
        this.unidad = unidad;
        this.precio = precio;
        this.stockMinimo = stockMinimo;
        this.activo = true;
    }

    /**
     * Actualiza los datos editables del producto.
     *
     * @param nuevoCodigo      código
     * @param nuevaDescripcion descripción
     * @param nuevaCategoria   categoría
     * @param nuevaUnidad      unidad
     * @param nuevoPrecio      precio
     * @param nuevoMinimo      stock mínimo
     * @param nuevoActivo      si el producto sigue activo
     */
    public void actualizar(String nuevoCodigo, String nuevaDescripcion, String nuevaCategoria,
                           String nuevaUnidad, double nuevoPrecio, int nuevoMinimo, boolean nuevoActivo) {
        this.codigo = nuevoCodigo;
        this.descripcion = nuevaDescripcion;
        this.categoria = nuevaCategoria;
        this.unidad = nuevaUnidad;
        this.precio = nuevoPrecio;
        this.stockMinimo = nuevoMinimo;
        this.activo = nuevoActivo;
    }

    /**
     * Devuelve el código del producto.
     *
     * @return código
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve la descripción del producto.
     *
     * @return descripción
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Devuelve la categoría.
     *
     * @return categoría
     */
    public String getCategoria() {
        return categoria;
    }

    /**
     * Devuelve la unidad de medida.
     *
     * @return unidad
     */
    public String getUnidad() {
        return unidad;
    }

    /**
     * Devuelve el precio de venta.
     *
     * @return precio en pesos
     */
    public double getPrecio() {
        return precio;
    }

    /**
     * Devuelve el stock mínimo.
     *
     * @return stock mínimo
     */
    public int getStockMinimo() {
        return stockMinimo;
    }

    /**
     * Indica si el producto está activo.
     *
     * @return {@code true} si está activo
     */
    public boolean isActivo() {
        return activo;
    }

    @Override
    public String toString() {
        return String.format("%s - %s", codigo, descripcion);
    }
}
