package co.agroinsumos.agrocontrol.modelo;

import java.io.Serializable;

/**
 * Clase base de todas las entidades del dominio. Centraliza el identificador
 * numérico que en el prototipo web manejaba la función {@code DB.nextId}.
 */
public abstract class Entidad implements Serializable {

    private static final long serialVersionUID = 1L;

    private int id;

    /**
     * Crea una entidad con el identificador indicado.
     *
     * @param id identificador único dentro de su colección
     */
    protected Entidad(int id) {
        this.id = id;
    }

    /**
     * Devuelve el identificador de la entidad.
     *
     * @return identificador único
     */
    public int getId() {
        return id;
    }
}
