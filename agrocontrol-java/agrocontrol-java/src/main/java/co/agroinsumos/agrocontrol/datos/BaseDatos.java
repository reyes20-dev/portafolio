package co.agroinsumos.agrocontrol.datos;

import co.agroinsumos.agrocontrol.modelo.Cliente;
import co.agroinsumos.agrocontrol.modelo.Entidad;
import co.agroinsumos.agrocontrol.modelo.Movimiento;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Contenedor en memoria de todas las colecciones del sistema. Reemplaza el
 * objeto {@code DB.data} del prototipo web y se guarda completo en disco.
 */
public class BaseDatos implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Producto> productos = new ArrayList<>();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Movimiento> movimientos = new ArrayList<>();
    private final List<Pedido> pedidos = new ArrayList<>();

    /**
     * Calcula el siguiente identificador de una colección.
     *
     * @param coleccion lista de entidades
     * @return máximo id existente más uno
     */
    public static int siguienteId(List<? extends Entidad> coleccion) {
        int maximo = 0;
        for (Entidad entidad : coleccion) {
            maximo = Math.max(maximo, entidad.getId());
        }
        return maximo + 1;
    }

    /**
     * Busca un producto por su identificador.
     *
     * @param id identificador
     * @return producto, si existe
     */
    public Optional<Producto> producto(int id) {
        return productos.stream().filter(p -> p.getId() == id).findFirst();
    }

    /**
     * Busca un cliente por su identificador.
     *
     * @param id identificador
     * @return cliente, si existe
     */
    public Optional<Cliente> cliente(int id) {
        return clientes.stream().filter(c -> c.getId() == id).findFirst();
    }

    /**
     * Busca un pedido por su identificador.
     *
     * @param id identificador
     * @return pedido, si existe
     */
    public Optional<Pedido> pedido(int id) {
        return pedidos.stream().filter(p -> p.getId() == id).findFirst();
    }

    /**
     * Devuelve la colección de productos.
     *
     * @return lista mutable de productos
     */
    public List<Producto> getProductos() {
        return productos;
    }

    /**
     * Devuelve la colección de clientes.
     *
     * @return lista mutable de clientes
     */
    public List<Cliente> getClientes() {
        return clientes;
    }

    /**
     * Devuelve la colección de movimientos.
     *
     * @return lista mutable de movimientos
     */
    public List<Movimiento> getMovimientos() {
        return movimientos;
    }

    /**
     * Devuelve la colección de pedidos.
     *
     * @return lista mutable de pedidos
     */
    public List<Pedido> getPedidos() {
        return pedidos;
    }
}
