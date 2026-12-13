package co.agroinsumos.agrocontrol.modelo;

import java.time.LocalDateTime;

/**
 * Entrada o salida de inventario. Las existencias de un producto son la suma
 * de sus entradas menos la suma de sus salidas.
 */
public class Movimiento extends Entidad {

    private static final long serialVersionUID = 1L;

    private final LocalDateTime fecha;
    private final int productoId;
    private final TipoMovimiento tipo;
    private final String motivo;
    private final int cantidad;
    private final String referencia;
    private final String usuario;

    /**
     * Crea un movimiento de inventario.
     *
     * @param id         identificador
     * @param fecha      fecha del movimiento
     * @param productoId producto afectado
     * @param tipo       entrada o salida
     * @param motivo     compra, venta, devolución o ajuste
     * @param cantidad   cantidad movida (siempre positiva)
     * @param referencia documento o pedido de soporte
     * @param usuario    usuario que lo registra
     */
    public Movimiento(int id, LocalDateTime fecha, int productoId, TipoMovimiento tipo, String motivo,
                      int cantidad, String referencia, String usuario) {
        super(id);
        this.fecha = fecha;
        this.productoId = productoId;
        this.tipo = tipo;
        this.motivo = motivo;
        this.cantidad = cantidad;
        this.referencia = referencia;
        this.usuario = usuario;
    }

    /**
     * Devuelve el efecto del movimiento sobre las existencias.
     *
     * @return cantidad positiva si es entrada, negativa si es salida
     */
    public int efecto() {
        int resultado;
        if (tipo == TipoMovimiento.ENTRADA) {
            resultado = cantidad;
        } else {
            resultado = -cantidad;
        }
        return resultado;
    }

    /**
     * Devuelve la fecha.
     *
     * @return fecha
     */
    public LocalDateTime getFecha() {
        return fecha;
    }

    /**
     * Devuelve el producto.
     *
     * @return id del producto
     */
    public int getProductoId() {
        return productoId;
    }

    /**
     * Devuelve el tipo.
     *
     * @return entrada o salida
     */
    public TipoMovimiento getTipo() {
        return tipo;
    }

    /**
     * Devuelve el motivo.
     *
     * @return motivo
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Devuelve la cantidad.
     *
     * @return cantidad positiva
     */
    public int getCantidad() {
        return cantidad;
    }

    /**
     * Devuelve la referencia.
     *
     * @return referencia
     */
    public String getReferencia() {
        return referencia;
    }

    /**
     * Devuelve el usuario.
     *
     * @return usuario
     */
    public String getUsuario() {
        return usuario;
    }
}
