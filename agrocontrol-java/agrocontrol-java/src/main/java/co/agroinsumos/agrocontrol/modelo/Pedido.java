package co.agroinsumos.agrocontrol.modelo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido de un cliente con sus líneas y su historial de estados.
 */
public class Pedido extends Entidad {

    private static final long serialVersionUID = 1L;

    private final String codigo;
    private final LocalDateTime fecha;
    private final int clienteId;
    private final List<LineaPedido> lineas;
    private final List<CambioEstado> historial = new ArrayList<>();
    private EstadoPedido estado;

    /**
     * Crea un pedido en estado {@link EstadoPedido#REGISTRADO}.
     *
     * @param id        identificador
     * @param codigo    consecutivo único (PED-0001)
     * @param fecha     fecha de registro
     * @param clienteId cliente que hace el pedido
     * @param lineas    productos pedidos
     * @param usuario   usuario que lo registra
     */
    public Pedido(int id, String codigo, LocalDateTime fecha, int clienteId, List<LineaPedido> lineas,
                  String usuario) {
        super(id);
        this.codigo = codigo;
        this.fecha = fecha;
        this.clienteId = clienteId;
        this.lineas = new ArrayList<>(lineas);
        this.estado = EstadoPedido.REGISTRADO;
        this.historial.add(new CambioEstado(fecha, EstadoPedido.REGISTRADO, usuario));
    }

    /**
     * Cambia el estado del pedido y deja constancia en el historial.
     *
     * @param nuevoEstado estado destino
     * @param momento     fecha y hora del cambio
     * @param usuario     usuario que hace el cambio
     */
    public void cambiarEstado(EstadoPedido nuevoEstado, LocalDateTime momento, String usuario) {
        this.estado = nuevoEstado;
        this.historial.add(new CambioEstado(momento, nuevoEstado, usuario));
    }

    /**
     * Calcula el valor total del pedido.
     *
     * @return suma de los subtotales de las líneas
     */
    public double total() {
        double suma = 0;
        for (LineaPedido linea : lineas) {
            suma += linea.subtotal();
        }
        return suma;
    }

    /**
     * Devuelve la cantidad pedida de un producto en este pedido.
     *
     * @param productoId producto a consultar
     * @return cantidad total pedida de ese producto
     */
    public int cantidadDe(int productoId) {
        int cantidad = 0;
        for (LineaPedido linea : lineas) {
            if (linea.getProductoId() == productoId) {
                cantidad += linea.getCantidad();
            }
        }
        return cantidad;
    }

    /**
     * Devuelve el código del pedido.
     *
     * @return código PED-####
     */
    public String getCodigo() {
        return codigo;
    }

    /**
     * Devuelve la fecha de registro.
     *
     * @return fecha
     */
    public LocalDateTime getFecha() {
        return fecha;
    }

    /**
     * Devuelve el cliente del pedido.
     *
     * @return id del cliente
     */
    public int getClienteId() {
        return clienteId;
    }

    /**
     * Devuelve las líneas del pedido.
     *
     * @return lista de solo lectura
     */
    public List<LineaPedido> getLineas() {
        return Collections.unmodifiableList(lineas);
    }

    /**
     * Devuelve el historial de estados.
     *
     * @return lista de solo lectura
     */
    public List<CambioEstado> getHistorial() {
        return Collections.unmodifiableList(historial);
    }

    /**
     * Devuelve el estado actual.
     *
     * @return estado
     */
    public EstadoPedido getEstado() {
        return estado;
    }
}
