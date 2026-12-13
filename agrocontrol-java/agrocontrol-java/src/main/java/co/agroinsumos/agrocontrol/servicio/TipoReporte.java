package co.agroinsumos.agrocontrol.servicio;

/**
 * Reportes disponibles en el módulo de reportes.
 */
public enum TipoReporte {

    EXISTENCIAS("Existencias actuales"),
    BAJO_MINIMO("Productos bajo stock mínimo"),
    VENTAS("Ventas por periodo"),
    ROTACION("Rotación por producto");

    private final String titulo;

    /**
     * Crea el tipo de reporte.
     *
     * @param titulo título del reporte
     */
    TipoReporte(String titulo) {
        this.titulo = titulo;
    }

    /**
     * Devuelve el título del reporte.
     *
     * @return título
     */
    public String getTitulo() {
        return titulo;
    }

    @Override
    public String toString() {
        return titulo;
    }
}
