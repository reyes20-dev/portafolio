package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.BaseDatos;
import co.agroinsumos.agrocontrol.datos.Persistencia;
import co.agroinsumos.agrocontrol.modelo.Movimiento;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Cálculo de existencias y registro de movimientos de inventario.
 * <p>
 * Regla central: las existencias no se guardan como un número editable; se
 * calculan sumando entradas y restando salidas, como el saldo de un extracto
 * bancario.
 */
public class InventarioServicio {

    private final BaseDatos bd;
    private final Persistencia persistencia;

    /**
     * Crea el servicio.
     *
     * @param bd           base de datos
     * @param persistencia almacenamiento
     */
    public InventarioServicio(BaseDatos bd, Persistencia persistencia) {
        this.bd = bd;
        this.persistencia = persistencia;
    }

    /**
     * Calcula las existencias actuales de un producto.
     *
     * @param productoId producto
     * @return entradas menos salidas
     */
    public int existencias(int productoId) {
        int total = 0;
        for (Movimiento movimiento : bd.getMovimientos()) {
            if (movimiento.getProductoId() == productoId) {
                total += movimiento.efecto();
            }
        }
        return total;
    }

    /**
     * Calcula la cantidad comprometida en pedidos que aún no salen de bodega.
     *
     * @param productoId       producto
     * @param exceptoPedidoId  pedido que se excluye del cálculo (0 para ninguno)
     * @return cantidad reservada
     */
    public int reservado(int productoId, int exceptoPedidoId) {
        int total = 0;
        for (Pedido pedido : bd.getPedidos()) {
            if (pedido.getEstado().esPendiente() && pedido.getId() != exceptoPedidoId) {
                total += pedido.cantidadDe(productoId);
            }
        }
        return total;
    }

    /**
     * Calcula lo que se puede vender de un producto: existencias menos lo
     * reservado en pedidos pendientes.
     *
     * @param productoId producto
     * @return cantidad disponible
     */
    public int disponible(int productoId) {
        return existencias(productoId) - reservado(productoId, 0);
    }

    /**
     * Indica si un producto activo está en o por debajo de su stock mínimo.
     *
     * @param producto producto
     * @return {@code true} si debe generar alerta
     */
    public boolean enAlerta(Producto producto) {
        return producto.isActivo() && existencias(producto.getId()) <= producto.getStockMinimo();
    }

    /**
     * Devuelve los productos activos en o por debajo del stock mínimo.
     *
     * @return productos en alerta
     */
    public List<Producto> productosBajoMinimo() {
        return bd.getProductos().stream().filter(this::enAlerta).collect(Collectors.toList());
    }

    /**
     * Registra una entrada o salida manual de inventario.
     *
     * @param productoId producto
     * @param tipo       entrada o salida
     * @param motivo     motivo del movimiento
     * @param cantidad   cantidad (mayor que cero)
     * @param referencia documento de soporte
     * @param usuario    usuario que registra
     * @return {@code true} si después del movimiento el producto quedó en alerta
     * @throws ReglaNegocioException si la cantidad no es válida o la salida supera las existencias
     */
    public boolean registrarMovimiento(int productoId, TipoMovimiento tipo, String motivo, int cantidad,
                                       String referencia, String usuario) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor que cero");
        }
        Producto producto = bd.producto(productoId)
                .orElseThrow(() -> new ReglaNegocioException("El producto no existe"));
        int actuales = existencias(productoId);
        if (tipo == TipoMovimiento.SALIDA && cantidad > actuales) {
            throw new ReglaNegocioException(String.format("La salida supera las existencias (%d)", actuales));
        }
        int id = BaseDatos.siguienteId(bd.getMovimientos());
        bd.getMovimientos().add(new Movimiento(id, LocalDateTime.now(), productoId, tipo, motivo, cantidad,
                referencia, usuario));
        persistencia.guardar(bd);
        return enAlerta(producto);
    }

    /**
     * Devuelve los últimos movimientos registrados, del más reciente al más
     * antiguo.
     *
     * @param limite número máximo de movimientos
     * @return movimientos recientes
     */
    public List<Movimiento> ultimosMovimientos(int limite) {
        return bd.getMovimientos().stream()
                .sorted(Comparator.comparing(Movimiento::getFecha).thenComparing(Movimiento::getId).reversed())
                .limit(limite)
                .collect(Collectors.toList());
    }
}
