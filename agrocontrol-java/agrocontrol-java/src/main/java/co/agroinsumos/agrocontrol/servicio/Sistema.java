package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.BaseDatos;
import co.agroinsumos.agrocontrol.datos.DatosDemo;
import co.agroinsumos.agrocontrol.datos.Persistencia;
import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.modelo.Usuario;

import java.time.LocalDateTime;

/**
 * Punto de acceso único a los servicios del sistema (patrón fachada). La
 * interfaz gráfica solo conoce esta clase y la sesión activa.
 */
public class Sistema {

    private final Persistencia persistencia;
    private BaseDatos bd;
    private AutenticacionServicio autenticacion;
    private ProductoServicio productos;
    private ClienteServicio clientes;
    private InventarioServicio inventario;
    private PedidoServicio pedidos;
    private ReporteServicio reportes;
    private Usuario sesion;

    /**
     * Crea el sistema cargando los datos desde la persistencia.
     *
     * @param persistencia almacenamiento a usar
     */
    public Sistema(Persistencia persistencia) {
        this.persistencia = persistencia;
        conectar(persistencia.cargar());
    }

    /**
     * Crea los servicios sobre una base de datos.
     *
     * @param baseDatos base de datos
     */
    private void conectar(BaseDatos baseDatos) {
        this.bd = baseDatos;
        this.autenticacion = new AutenticacionServicio(DatosDemo.USUARIOS);
        this.inventario = new InventarioServicio(bd, persistencia);
        this.productos = new ProductoServicio(bd, persistencia);
        this.clientes = new ClienteServicio(bd, persistencia);
        this.pedidos = new PedidoServicio(bd, persistencia, inventario);
        this.reportes = new ReporteServicio(bd, inventario);
    }

    /**
     * Restablece los datos de demostración (solo administrador).
     *
     * @throws ReglaNegocioException si el usuario no es administrador
     */
    public void restablecerDatos() {
        if (sesion == null || sesion.getRol() != Rol.ADMINISTRADOR) {
            throw new ReglaNegocioException("Solo el administrador puede restablecer los datos");
        }
        BaseDatos nueva = DatosDemo.crear(LocalDateTime.now());
        persistencia.guardar(nueva);
        conectar(nueva);
    }

    /**
     * Intenta iniciar sesión.
     *
     * @param usuario nombre de usuario
     * @param clave   contraseña
     * @return {@code true} si las credenciales son válidas
     */
    public boolean iniciarSesion(String usuario, String clave) {
        sesion = autenticacion.iniciarSesion(usuario, clave).orElse(null);
        return sesion != null;
    }

    /**
     * Cierra la sesión activa.
     */
    public void cerrarSesion() {
        sesion = null;
    }

    /**
     * Devuelve el usuario con sesión activa.
     *
     * @return usuario, o {@code null} si no hay sesión
     */
    public Usuario getSesion() {
        return sesion;
    }

    /**
     * Devuelve la base de datos activa.
     *
     * @return base de datos
     */
    public BaseDatos getBaseDatos() {
        return bd;
    }

    /**
     * Devuelve el servicio de productos.
     *
     * @return servicio de productos
     */
    public ProductoServicio productos() {
        return productos;
    }

    /**
     * Devuelve el servicio de clientes.
     *
     * @return servicio de clientes
     */
    public ClienteServicio clientes() {
        return clientes;
    }

    /**
     * Devuelve el servicio de inventario.
     *
     * @return servicio de inventario
     */
    public InventarioServicio inventario() {
        return inventario;
    }

    /**
     * Devuelve el servicio de pedidos.
     *
     * @return servicio de pedidos
     */
    public PedidoServicio pedidos() {
        return pedidos;
    }

    /**
     * Devuelve el servicio de reportes.
     *
     * @return servicio de reportes
     */
    public ReporteServicio reportes() {
        return reportes;
    }
}
