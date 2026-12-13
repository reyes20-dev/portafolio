package co.agroinsumos.agrocontrol.modelo;

/**
 * Secciones de la aplicación que aparecen en el menú lateral.
 */
public enum Vista {

    INICIO("Panel principal"),
    PRODUCTOS("Productos"),
    INVENTARIO("Inventario"),
    PEDIDOS("Pedidos"),
    CLIENTES("Clientes"),
    REPORTES("Reportes");

    private final String titulo;

    /**
     * Crea una vista con su título.
     *
     * @param titulo texto que se muestra en el menú y en el encabezado
     */
    Vista(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Devuelve el título de la vista.
     *
     * @return título legible
     */
    public String getTitulo() {
        return titulo;
    }
}
