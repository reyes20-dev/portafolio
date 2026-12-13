package co.agroinsumos.agrocontrol.modelo;

import java.io.Serializable;

/**
 * Usuario que puede iniciar sesión en el sistema.
 */
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String usuario;
    private final String clave;
    private final String nombre;
    private final Rol rol;

    /**
     * Crea un usuario.
     *
     * @param usuario nombre de inicio de sesión
     * @param clave   contraseña
     * @param nombre  nombre completo
     * @param rol     perfil asignado
     */
    public Usuario(String usuario, String clave, String nombre, Rol rol) {
        this.usuario = usuario;
        this.clave = clave;
        this.nombre = nombre;
        this.rol = rol;
    }

    /**
     * Verifica si las credenciales coinciden con las del usuario.
     *
     * @param usuarioIngresado nombre de usuario digitado
     * @param claveIngresada   contraseña digitada
     * @return {@code true} si ambas coinciden
     */
    public boolean coincide(String usuarioIngresado, String claveIngresada) {
        return usuario.equals(usuarioIngresado) && clave.equals(claveIngresada);
    }

    /**
     * Devuelve el nombre de inicio de sesión.
     *
     * @return usuario
     */
    public String getUsuario() {
        return usuario;
    }

    /**
     * Devuelve el nombre completo.
     *
     * @return nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el perfil del usuario.
     *
     * @return rol
     */
    public Rol getRol() {
        return rol;
    }
}
