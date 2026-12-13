package co.agroinsumos.agrocontrol.modelo;

import java.util.List;

/**
 * Perfiles de usuario del sistema y las vistas que cada uno puede abrir.
 * Equivale a la constante {@code ROLES} del prototipo web.
 */
public enum Rol {

    ADMINISTRADOR("Administrador", List.of(Vista.INICIO, Vista.PRODUCTOS, Vista.INVENTARIO,
            Vista.PEDIDOS, Vista.CLIENTES, Vista.REPORTES)),
    VENDEDOR("Vendedor", List.of(Vista.INICIO, Vista.PEDIDOS, Vista.CLIENTES, Vista.PRODUCTOS)),
    BODEGUERO("Bodeguero", List.of(Vista.INICIO, Vista.PEDIDOS, Vista.INVENTARIO, Vista.PRODUCTOS));

    private final String etiqueta;
    private final List<Vista> vistas;

    /**
     * Crea un rol con su etiqueta y sus vistas autorizadas.
     *
     * @param etiqueta nombre legible del rol
     * @param vistas   vistas a las que tiene acceso
     */
    Rol(String etiqueta, List<Vista> vistas) {
        this.etiqueta = etiqueta;
        this.vistas = vistas;
    }

    /**
     * Devuelve el nombre legible del rol.
     *
     * @return etiqueta del rol
     */
    public String getEtiqueta() {
        return etiqueta;
    }

    /**
     * Devuelve las vistas autorizadas para el rol, en el orden del menú.
     *
     * @return lista inmutable de vistas
     */
    public List<Vista> getVistas() {
        return vistas;
    }

    /**
     * Indica si el rol puede abrir la vista indicada.
     *
     * @param vista vista a consultar
     * @return {@code true} si la vista está autorizada
     */
    public boolean puedeVer(Vista vista) {
        return vistas.contains(vista);
    }
}
