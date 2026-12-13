package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.DatosDemo;
import co.agroinsumos.agrocontrol.datos.MemoriaPersistencia;
import co.agroinsumos.agrocontrol.modelo.EstadoPedido;
import co.agroinsumos.agrocontrol.modelo.LineaPedido;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.modelo.Usuario;
import org.junit.Before;
import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de captura de pedidos y flujo de estados.
 */
public class PedidoServicioTest {

    private Sistema sistema;
    private Usuario admin;
    private Usuario vendedor;
    private Usuario bodega;

    /**
     * Prepara el sistema y los tres usuarios.
     */
    @Before
    public void preparar() {
        sistema = new Sistema(new MemoriaPersistencia());
        admin = DatosDemo.USUARIOS.get(0);
        vendedor = DatosDemo.USUARIOS.get(1);
        bodega = DatosDemo.USUARIOS.get(2);
    }

    /**
     * Un pedido válido recibe el siguiente consecutivo y queda registrado.
     */
    @Test
    public void registraPedidoConConsecutivo() {
        Pedido pedido = sistema.pedidos().registrar(1, List.of(new LineaPedido(2, 5, 182000)), vendedor);
        assertEquals("PED-0006", pedido.getCodigo());
        assertEquals(EstadoPedido.REGISTRADO, pedido.getEstado());
        assertEquals(910000, pedido.total(), 0.01);
    }

    /**
     * No se puede pedir más de lo disponible (CA de validación: 50 bultos con 8 disponibles).
     */
    @Test
    public void rechazaPedidoSinDisponibilidad() {
        ReglaNegocioException error = assertThrows(ReglaNegocioException.class,
                () -> sistema.pedidos().registrar(1, List.of(new LineaPedido(3, 50, 198000)), vendedor));
        assertTrue(error.getMessage().contains("8"));
    }

    /**
     * Dos líneas del mismo producto se suman antes de validar.
     */
    @Test
    public void sumaLineasRepetidasAlValidar() {
        List<LineaPedido> lineas = List.of(new LineaPedido(3, 5, 198000), new LineaPedido(3, 5, 198000));
        assertThrows(ReglaNegocioException.class, () -> sistema.pedidos().registrar(1, lineas, vendedor));
    }

    /**
     * Un pedido sin productos se rechaza.
     */
    @Test
    public void rechazaPedidoVacio() {
        assertThrows(ReglaNegocioException.class, () -> sistema.pedidos().registrar(1, List.of(), vendedor));
    }

    /**
     * El bodeguero no captura pedidos.
     */
    @Test
    public void bodegueroNoRegistraPedidos() {
        assertThrows(ReglaNegocioException.class,
                () -> sistema.pedidos().registrar(1, List.of(new LineaPedido(1, 1, 165000)), bodega));
    }

    /**
     * Al despachar se generan las salidas y bajan las existencias (CA-03).
     */
    @Test
    public void despacharDescuentaInventario() {
        int antes = sistema.inventario().existencias(5);
        sistema.pedidos().cambiarEstado(4, EstadoPedido.DESPACHADO, bodega);
        assertEquals(antes - 6, sistema.inventario().existencias(5));
        assertEquals(0, sistema.inventario().reservado(5, 0));
    }

    /**
     * Cada cambio de estado queda en el historial con el usuario.
     */
    @Test
    public void historialRegistraUsuario() {
        Pedido pedido = sistema.pedidos().cambiarEstado(5, EstadoPedido.EN_PREPARACION, bodega);
        assertEquals("bodega", pedido.getHistorial().get(pedido.getHistorial().size() - 1).getUsuario());
    }

    /**
     * El vendedor solo puede anular pedidos registrados.
     */
    @Test
    public void permisosDeTransicionPorPerfil() {
        Pedido registrado = sistema.getBaseDatos().pedido(5).orElseThrow();
        Pedido enPreparacion = sistema.getBaseDatos().pedido(4).orElseThrow();
        assertEquals(List.of(EstadoPedido.ANULADO), sistema.pedidos().transiciones(registrado, Rol.VENDEDOR));
        assertTrue(sistema.pedidos().transiciones(enPreparacion, Rol.VENDEDOR).isEmpty());
        assertFalse(sistema.pedidos().transiciones(enPreparacion, Rol.BODEGUERO).contains(EstadoPedido.ANULADO));
        assertEquals(2, sistema.pedidos().transiciones(enPreparacion, Rol.ADMINISTRADOR).size());
    }

    /**
     * Un salto no permitido en el flujo se rechaza.
     */
    @Test
    public void rechazaSaltoDeEstado() {
        assertThrows(ReglaNegocioException.class,
                () -> sistema.pedidos().cambiarEstado(5, EstadoPedido.ENTREGADO, admin));
    }

    /**
     * El bodeguero ve primero el pedido más antiguo.
     */
    @Test
    public void bodegueroVePedidosEnOrdenDeLlegada() {
        List<Pedido> lista = sistema.pedidos().buscar(null, "", Rol.BODEGUERO);
        assertEquals("PED-0001", lista.get(0).getCodigo());
        List<Pedido> listaAdmin = sistema.pedidos().buscar(null, "", Rol.ADMINISTRADOR);
        assertEquals("PED-0005", listaAdmin.get(0).getCodigo());
    }

    /**
     * Las ventas de los últimos 30 días suman los pedidos despachados y entregados.
     */
    @Test
    public void calculaVentasUltimos30Dias() {
        assertEquals(1980000 + 468000 + 3404000 + 1840000 + 348000, sistema.pedidos().ventasUltimosDias(30), 0.01);
        assertEquals(2, sistema.pedidos().pendientes());
    }
}
