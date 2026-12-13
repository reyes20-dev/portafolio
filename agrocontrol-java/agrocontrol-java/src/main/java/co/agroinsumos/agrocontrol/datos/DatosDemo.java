package co.agroinsumos.agrocontrol.datos;

import co.agroinsumos.agrocontrol.modelo.Cliente;
import co.agroinsumos.agrocontrol.modelo.EstadoPedido;
import co.agroinsumos.agrocontrol.modelo.LineaPedido;
import co.agroinsumos.agrocontrol.modelo.Movimiento;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;
import co.agroinsumos.agrocontrol.modelo.Usuario;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Datos de demostración: los mismos 10 productos, 5 clientes y 5 pedidos del
 * prototipo funcional de la Actividad 4.
 */
public final class DatosDemo {

    /** Usuarios de prueba del sistema. */
    public static final List<Usuario> USUARIOS = List.of(
            new Usuario("admin", "admin123", "Carlos Rincón", Rol.ADMINISTRADOR),
            new Usuario("vendedor", "vend123", "Laura Gómez", Rol.VENDEDOR),
            new Usuario("bodega", "bod123", "Jhon Parrado", Rol.BODEGUERO));

    /** Categorías del catálogo. */
    public static final List<String> CATEGORIAS = List.of("Fertilizantes", "Concentrados", "Veterinarios", "Herramientas");

    /** Unidades de medida. */
    public static final List<String> UNIDADES = List.of("Bulto", "Frasco", "Unidad", "Litro", "Kilogramo");

    /**
     * Constructor privado: clase de utilidad.
     */
    private DatosDemo() {
    }

    /**
     * Construye la base de datos inicial de demostración.
     *
     * @param hoy fecha de referencia para calcular fechas relativas
     * @return base de datos con productos, clientes, movimientos y pedidos
     */
    public static BaseDatos crear(LocalDateTime hoy) {
        BaseDatos bd = new BaseDatos();
        List<Producto> productos = bd.getProductos();
        productos.add(new Producto(1, "FER-001", "Urea 46% x 50 kg", "Fertilizantes", "Bulto", 165000, 20));
        productos.add(new Producto(2, "FER-002", "Triple 15 x 50 kg", "Fertilizantes", "Bulto", 182000, 15));
        productos.add(new Producto(3, "FER-003", "DAP 18-46-0 x 50 kg", "Fertilizantes", "Bulto", 198000, 10));
        productos.add(new Producto(4, "CON-001", "Concentrado ganado lechero x 40 kg", "Concentrados", "Bulto", 92000, 25));
        productos.add(new Producto(5, "CON-002", "Concentrado pollo engorde x 40 kg", "Concentrados", "Bulto", 104000, 20));
        productos.add(new Producto(6, "CON-003", "Sal mineralizada 8% x 40 kg", "Concentrados", "Bulto", 78000, 15));
        productos.add(new Producto(7, "VET-001", "Ivermectina 1% x 500 ml", "Veterinarios", "Frasco", 58000, 10));
        productos.add(new Producto(8, "VET-002", "Vacuna aftosa x 50 dosis", "Veterinarios", "Frasco", 46000, 12));
        productos.add(new Producto(9, "HER-001", "Machete 22\" Gavilán", "Herramientas", "Unidad", 32000, 8));
        productos.add(new Producto(10, "HER-002", "Fumigadora de espalda 20 L", "Herramientas", "Unidad", 185000, 4));

        List<Cliente> clientes = bd.getClientes();
        clientes.add(new Cliente(1, "17345210", "Finca La Esperanza (José Daza)", "3104567890", "Vereda Guayabal", "Cabuyaro", true));
        clientes.add(new Cliente(2, "40387561", "Hato El Porvenir (María Ruiz)", "3207654321", "Vereda Viso de Upía", "Cabuyaro", true));
        clientes.add(new Cliente(3, "900456123", "Asociación Arroceros del Upía", "3112223344", "Casco urbano", "Cabuyaro", true));
        clientes.add(new Cliente(4, "86054321", "Granja San Isidro (Pedro Moreno)", "3159876543", "Vereda Los Mangos", "Barranca de Upía", true));
        clientes.add(new Cliente(5, "1121876543", "Finca Las Palmas (Ana Velásquez)", "3006781234", "Vereda Puerto Arimena", "Cabuyaro", true));

        int[] stockInicial = {60, 40, 18, 55, 22, 30, 14, 20, 25, 6};
        for (int i = 0; i < stockInicial.length; i++) {
            agregarMovimiento(bd, hoy.minusDays(30), i + 1, TipoMovimiento.ENTRADA, "Compra",
                    stockInicial[i], "Inventario inicial", "admin");
        }

        agregarPedido(bd, hoy.minusDays(20), 1, EstadoPedido.ENTREGADO, new LineaPedido(1, 12, 165000), new LineaPedido(6, 6, 78000));
        agregarPedido(bd, hoy.minusDays(15), 3, EstadoPedido.ENTREGADO, new LineaPedido(2, 10, 182000), new LineaPedido(3, 8, 198000));
        agregarPedido(bd, hoy.minusDays(9), 2, EstadoPedido.DESPACHADO, new LineaPedido(4, 20, 92000), new LineaPedido(7, 6, 58000));
        agregarPedido(bd, hoy.minusDays(4), 4, EstadoPedido.EN_PREPARACION, new LineaPedido(5, 6, 104000), new LineaPedido(9, 4, 32000));
        agregarPedido(bd, hoy.minusDays(1), 5, EstadoPedido.REGISTRADO, new LineaPedido(1, 8, 165000), new LineaPedido(8, 3, 46000));

        agregarMovimiento(bd, hoy.minusDays(6), 3, TipoMovimiento.SALIDA, "Ajuste", 2, "Bulto roto en bodega", "admin");
        return bd;
    }

    /**
     * Agrega un pedido histórico y, si ya salió de bodega, sus salidas de
     * inventario.
     *
     * @param bd        base de datos
     * @param fecha     fecha del pedido
     * @param clienteId cliente
     * @param estado    estado final del pedido
     * @param lineas    productos pedidos
     */
    private static void agregarPedido(BaseDatos bd, LocalDateTime fecha, int clienteId, EstadoPedido estado,
                                      LineaPedido... lineas) {
        int id = BaseDatos.siguienteId(bd.getPedidos());
        String codigo = String.format("PED-%04d", id);
        Pedido pedido = new Pedido(id, codigo, fecha, clienteId, List.of(lineas), "vendedor");
        if (estado != EstadoPedido.REGISTRADO) {
            pedido.cambiarEstado(estado, fecha, "bodega");
        }
        if (estado.esVenta()) {
            for (LineaPedido linea : lineas) {
                agregarMovimiento(bd, fecha, linea.getProductoId(), TipoMovimiento.SALIDA, "Venta",
                        linea.getCantidad(), codigo, "bodega");
            }
        }
        bd.getPedidos().add(pedido);
    }

    /**
     * Agrega un movimiento de inventario.
     *
     * @param bd         base de datos
     * @param fecha      fecha
     * @param productoId producto
     * @param tipo       entrada o salida
     * @param motivo     motivo
     * @param cantidad   cantidad
     * @param referencia referencia
     * @param usuario    usuario
     */
    private static void agregarMovimiento(BaseDatos bd, LocalDateTime fecha, int productoId, TipoMovimiento tipo,
                                          String motivo, int cantidad, String referencia, String usuario) {
        int id = BaseDatos.siguienteId(bd.getMovimientos());
        bd.getMovimientos().add(new Movimiento(id, fecha, productoId, tipo, motivo, cantidad, referencia, usuario));
    }
}
