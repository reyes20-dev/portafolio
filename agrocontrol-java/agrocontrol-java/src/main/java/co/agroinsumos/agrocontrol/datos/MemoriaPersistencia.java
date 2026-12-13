package co.agroinsumos.agrocontrol.datos;

import java.time.LocalDateTime;

/**
 * Persistencia que solo vive en memoria. Se usa en las pruebas unitarias para
 * no escribir archivos.
 */
public class MemoriaPersistencia implements Persistencia {

    private int guardados;

    /**
     * Devuelve una base de datos de demostración nueva.
     *
     * @return base de datos
     */
    @Override
    public BaseDatos cargar() {
        return DatosDemo.crear(LocalDateTime.now());
    }

    /**
     * Solo cuenta cuántas veces se pidió guardar.
     *
     * @param baseDatos datos (no se usan)
     */
    @Override
    public void guardar(BaseDatos baseDatos) {
        guardados++;
    }

    /**
     * Devuelve cuántas veces se llamó a {@link #guardar(BaseDatos)}.
     *
     * @return número de guardados
     */
    public int getGuardados() {
        return guardados;
    }
}
