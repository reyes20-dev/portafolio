package co.agroinsumos.agrocontrol.modelo;

/**
 * Tipo de movimiento de inventario.
 */
public enum TipoMovimiento {

    ENTRADA("Entrada"),
    SALIDA("Salida");

    private final String etiqueta;

    /**
     * Crea un tipo de movimiento con su etiqueta.
     *
     * @param etiqueta texto legible
     */
    TipoMovimiento(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el texto legible del tipo.
     *
     * @return etiqueta
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
