package co.agroinsumos.agrocontrol.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * Registro histórico de un cambio de estado de un pedido.
 */
public class CambioEstado implements Serializable {

    private static final long serialVersionUID = 1L;

    private final LocalDateTime fecha;
    private final EstadoPedido estado;
    private final String usuario;

    /**
     * Crea un registro de historial.
     *
     * @param fecha   momento del cambio
     * @param estado  estado al que pasó el pedido
     * @param usuario usuario que hizo el cambio
     */
    public CambioEstado(LocalDateTime fecha, EstadoPedido estado, String usuario) {
        this.fecha = fecha;
        this.estado = estado;
        this.usuario = usuario;
    }

    /**
     * Devuelve la fecha del cambio.
     *
     * @return fecha y hora
     */
    public LocalDateTime getFecha() {
        return fecha;
    }

    /**
     * Devuelve el estado registrado.
     *
     * @return estado
     */
    public EstadoPedido getEstado() {
        return estado;
    }

    /**
     * Devuelve el usuario que hizo el cambio.
     *
     * @return usuario
     */
    public String getUsuario() {
        return usuario;
    }
}
