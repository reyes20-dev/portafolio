package co.agroinsumos.agrocontrol.modelo;

import java.io.Serializable;

/**
 * Renglón de un pedido: un producto, la cantidad y el precio pactado.
 */
public class LineaPedido implements Serializable {

    private static final long serialVersionUID = 1L;

    private final int productoId;
    private final int cantidad;
    private final double precio;

    /**
     * Crea una línea de pedido.
     *
     * @param productoId producto pedido
     * @param cantidad   cantidad solicitada
     * @param precio     precio unitario al momento del pedido
     */
    public LineaPedido(int productoId, int cantidad, double precio) {
        this.productoId = productoId;
        this.cantidad = cantidad;
        this.precio = precio;
    }

    /**
     * Calcula el subtotal de la línea.
     *
     * @return cantidad por precio
     */
    public double subtotal() {
        return cantidad * precio;
    }

    /**
     * Devuelve el producto de la línea.
     *
     * @return id del producto
     */
    public int getProductoId() {
        return productoId;
    }

    /**
     * Devuelve la cantidad.
     *
     * @return cantidad
     */
    public int getCantidad() {
        return cantidad;
    }

    /**
     * Devuelve el precio unitario.
     *
     * @return precio
     */
    public double getPrecio() {
        return precio;
    }
}
