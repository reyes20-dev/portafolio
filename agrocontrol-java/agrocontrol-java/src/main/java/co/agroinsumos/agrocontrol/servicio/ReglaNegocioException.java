package co.agroinsumos.agrocontrol.servicio;

/**
 * Error que se lanza cuando una operación viola una regla de negocio
 * (stock insuficiente, código repetido, permiso denegado, etc.). La interfaz
 * muestra su mensaje al usuario.
 */
public class ReglaNegocioException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción con el mensaje que verá el usuario.
     *
     * @param mensaje explicación de la regla incumplida
     */
    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
