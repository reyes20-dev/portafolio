package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.BaseDatos;
import co.agroinsumos.agrocontrol.datos.Persistencia;
import co.agroinsumos.agrocontrol.modelo.EstadoPedido;
import co.agroinsumos.agrocontrol.modelo.LineaPedido;
import co.agroinsumos.agrocontrol.modelo.Movimiento;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;
import co.agroinsumos.agrocontrol.modelo.Usuario;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Captura de pedidos y gestión de su flujo de estados.
 */
public class PedidoServicio {

    private final BaseDatos bd;
    private final Persistencia persistencia;
    private final InventarioServicio inventario;

    /**
     * Crea el servicio.
     *
     * @param bd           base de datos
     * @param persistencia almacenamiento
     * @param inventario   servicio de inventario para validar disponibilidad
     */
    public PedidoServicio(BaseDatos bd, Persistencia persistencia, InventarioServicio inventario) {
        this.bd = bd;
        this.persistencia = persistencia;
        this.inventario = inventario;
    }

    /**
     * Lista los pedidos filtrados. Para el bodeguero se ordenan del más
     * antiguo al más reciente (orden de despacho); para los demás perfiles,
     * del más reciente al más antiguo.
     *
     * @param estado estado a filtrar, o {@code null} para todos
     * @param texto  texto a buscar en código o cliente
     * @param rol    perfil del usuario que consulta
     * @return pedidos filtrados y ordenados
     */
    public List<Pedido> buscar(EstadoPedido estado, String texto, Rol rol) {
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        Comparator<Pedido> orden = Comparator.comparing(Pedido::getFecha);
        if (rol != Rol.BODEGUERO) {
            orden = orden.reversed();
        }
        return bd.getPedidos().stream()
                .filter(p -> estado == null || p.getEstado() == estado)
                .filter(p -> buscado.isEmpty()
                        || p.getCodigo().toLowerCase(Locale.ROOT).contains(buscado)
                        || nombreCliente(p).toLowerCase(Locale.ROOT).contains(buscado))
                .sorted(orden)
                .collect(Collectors.toList());
    }

    /**
     * Devuelve los pedidos más recientes.
     *
     * @param limite cantidad máxima
     * @return pedidos del más reciente al más antiguo
     */
    public List<Pedido> recientes(int limite) {
        return bd.getPedidos().stream()
                .sorted(Comparator.comparing(Pedido::getFecha).reversed())
                .limit(limite)
                .collect(Collectors.toList());
    }

    /**
     * Cuenta los pedidos que aún no salen de bodega.
     *
     * @return pedidos registrados o en preparación
     */
    public long pendientes() {
        return bd.getPedidos().stream().filter(p -> p.getEstado().esPendiente()).count();
    }

    /**
     * Suma las ventas (pedidos despachados o entregados) de los últimos días.
     *
     * @param dias número de días hacia atrás
     * @return valor vendido
     */
    public double ventasUltimosDias(int dias) {
        LocalDateTime limite = LocalDateTime.now().minusDays(dias);
        return bd.getPedidos().stream()
                .filter(p -> p.getEstado().esVenta() && !p.getFecha().isBefore(limite))
                .mapToDouble(Pedido::total)
                .sum();
    }

    /**
     * Devuelve el nombre del cliente de un pedido.
     *
     * @param pedido pedido
     * @return nombre del cliente o un texto vacío si no existe
     */
    public String nombreCliente(Pedido pedido) {
        return bd.cliente(pedido.getClienteId()).map(c -> c.getNombre()).orElse("");
    }

    /**
     * Registra un pedido nuevo validando la disponibilidad de cada producto.
     *
     * @param clienteId cliente
     * @param lineas    productos y cantidades
     * @param usuario   usuario que registra
     * @return pedido creado con su código consecutivo
     * @throws ReglaNegocioException si no hay líneas o algún producto no tiene disponibilidad suficiente
     */
    public Pedido registrar(int clienteId, List<LineaPedido> lineas, Usuario usuario) {
        if (usuario.getRol() == Rol.BODEGUERO) {
            throw new ReglaNegocioException("Su perfil no puede registrar pedidos");
        }
        if (bd.cliente(clienteId).isEmpty()) {
            throw new ReglaNegocioException("Seleccione un cliente");
        }
        if (lineas.isEmpty()) {
            throw new ReglaNegocioException("Agregue al menos un producto");
        }
        Map<Integer, Integer> solicitado = new HashMap<>();
        for (LineaPedido linea : lineas) {
            if (linea.getCantidad() <= 0) {
                throw new ReglaNegocioException("Las cantidades deben ser mayores que cero");
            }
            solicitado.merge(linea.getProductoId(), linea.getCantidad(), Integer::sum);
        }
        for (Map.Entry<Integer, Integer> entrada : solicitado.entrySet()) {
            int disponible = inventario.disponible(entrada.getKey());
            if (entrada.getValue() > disponible) {
                String producto = bd.producto(entrada.getKey()).map(Producto::getDescripcion).orElse("");
                throw new ReglaNegocioException(String.format("%s: solo hay %d disponible(s)", producto, disponible));
            }
        }
        int id = BaseDatos.siguienteId(bd.getPedidos());
        String codigo = String.format("PED-%04d", id);
        Pedido pedido = new Pedido(id, codigo, LocalDateTime.now(), clienteId, lineas, usuario.getUsuario());
        bd.getPedidos().add(pedido);
        persistencia.guardar(bd);
        return pedido;
    }

    /**
     * Devuelve los estados a los que el usuario puede pasar el pedido.
     * <ul>
     *     <li>Administrador: todo el flujo.</li>
     *     <li>Bodeguero: preparación, despacho y entrega, sin anular.</li>
     *     <li>Vendedor: solo anular pedidos en estado registrado.</li>
     * </ul>
     *
     * @param pedido pedido
     * @param rol    perfil del usuario
     * @return estados permitidos
     */
    public List<EstadoPedido> transiciones(Pedido pedido, Rol rol) {
        List<EstadoPedido> permitidos = new ArrayList<>();
        for (EstadoPedido siguiente : pedido.getEstado().siguientes()) {
            boolean permitido;
            if (rol == Rol.ADMINISTRADOR) {
                permitido = true;
            } else if (rol == Rol.BODEGUERO) {
                permitido = siguiente != EstadoPedido.ANULADO;
            } else {
                permitido = siguiente == EstadoPedido.ANULADO && pedido.getEstado() == EstadoPedido.REGISTRADO;
            }
            if (permitido) {
                permitidos.add(siguiente);
            }
        }
        return permitidos;
    }

    /**
     * Cambia el estado de un pedido. Al pasar a despachado genera las salidas
     * de inventario con el código del pedido como referencia.
     *
     * @param pedidoId pedido
     * @param destino  nuevo estado
     * @param usuario  usuario que hace el cambio
     * @return pedido actualizado
     * @throws ReglaNegocioException si el cambio no está permitido o no hay existencias para despachar
     */
    public Pedido cambiarEstado(int pedidoId, EstadoPedido destino, Usuario usuario) {
        Pedido pedido = bd.pedido(pedidoId).orElseThrow(() -> new ReglaNegocioException("El pedido no existe"));
        if (!transiciones(pedido, usuario.getRol()).contains(destino)) {
            throw new ReglaNegocioException(String.format("No puede pasar el pedido de %s a %s",
                    pedido.getEstado().getEtiqueta(), destino.getEtiqueta()));
        }
        LocalDateTime ahora = LocalDateTime.now();
        if (destino == EstadoPedido.DESPACHADO) {
            for (LineaPedido linea : pedido.getLineas()) {
                int existencias = inventario.existencias(linea.getProductoId());
                if (linea.getCantidad() > existencias) {
                    String producto = bd.producto(linea.getProductoId()).map(Producto::getDescripcion).orElse("");
                    throw new ReglaNegocioException(String.format("Sin existencias suficientes de %s", producto));
                }
            }
            for (LineaPedido linea : pedido.getLineas()) {
                int id = BaseDatos.siguienteId(bd.getMovimientos());
                bd.getMovimientos().add(new Movimiento(id, ahora, linea.getProductoId(), TipoMovimiento.SALIDA,
                        "Venta", linea.getCantidad(), pedido.getCodigo(), usuario.getUsuario()));
            }
        }
        pedido.cambiarEstado(destino, ahora, usuario.getUsuario());
        persistencia.guardar(bd);
        return pedido;
    }
}
