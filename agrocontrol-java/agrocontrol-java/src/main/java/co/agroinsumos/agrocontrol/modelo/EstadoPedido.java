package co.agroinsumos.agrocontrol.modelo;

import java.util.List;

/**
 * Estados del ciclo de vida de un pedido y el flujo permitido entre ellos.
 */
public enum EstadoPedido {

    REGISTRADO("Registrado"),
    EN_PREPARACION("En preparación"),
    DESPACHADO("Despachado"),
    ENTREGADO("Entregado"),
    ANULADO("Anulado");

    private final String etiqueta;

    /**
     * Crea un estado con su etiqueta.
     *
     * @param etiqueta texto legible del estado
     */
    EstadoPedido(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    /**
     * Devuelve el texto legible del estado.
     *
     * @return etiqueta
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Indica si el pedido aún no ha salido de bodega, por lo que reserva
     * existencias.
     *
     * @return {@code true} si está registrado o en preparación
     */
    public boolean esPendiente() {
        return this == REGISTRADO || this == EN_PREPARACION;
    }

    /**
     * Indica si el pedido ya cuenta como venta (salió de bodega).
     *
     * @return {@code true} si está despachado o entregado
     */
    public boolean esVenta() {
        return this == DESPACHADO || this == ENTREGADO;
    }

    /**
     * Devuelve los estados a los que se puede pasar desde el actual, sin
     * considerar el perfil del usuario.
     *
     * @return estados siguientes del flujo
     */
    public List<EstadoPedido> siguientes() {
        List<EstadoPedido> resultado;
        switch (this) {
            case REGISTRADO:
                resultado = List.of(EN_PREPARACION, ANULADO);
                break;
            case EN_PREPARACION:
                resultado = List.of(DESPACHADO, ANULADO);
                break;
            case DESPACHADO:
                resultado = List.of(ENTREGADO);
                break;
            default:
                resultado = List.of();
                break;
        }
        return resultado;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
