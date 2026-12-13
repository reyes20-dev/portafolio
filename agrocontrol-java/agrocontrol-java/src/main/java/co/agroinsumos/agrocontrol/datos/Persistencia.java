package co.agroinsumos.agrocontrol.datos;

/**
 * Contrato de almacenamiento de la base de datos. Permite cambiar el medio
 * (archivo local hoy, base de datos relacional en producción) sin tocar los
 * servicios.
 */
public interface Persistencia {

    /**
     * Carga la base de datos guardada o crea la de demostración.
     *
     * @return base de datos lista para usar
     */
    BaseDatos cargar();

    /**
     * Guarda el estado actual de la base de datos.
     *
     * @param baseDatos datos a guardar
     */
    void guardar(BaseDatos baseDatos);
}
