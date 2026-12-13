package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.modelo.Usuario;

import java.util.List;
import java.util.Optional;

/**
 * Valida las credenciales de los usuarios.
 */
public class AutenticacionServicio {

    private final List<Usuario> usuarios;

    /**
     * Crea el servicio con la lista de usuarios registrados.
     *
     * @param usuarios usuarios del sistema
     */
    public AutenticacionServicio(List<Usuario> usuarios) {
        this.usuarios = usuarios;
    }

    /**
     * Busca el usuario cuyas credenciales coinciden.
     *
     * @param usuario nombre de usuario digitado
     * @param clave   contraseña digitada
     * @return usuario autenticado, o vacío si las credenciales no coinciden
     */
    public Optional<Usuario> iniciarSesion(String usuario, String clave) {
        String nombreLimpio = "";
        if (usuario != null) {
            nombreLimpio = usuario.trim();
        }
        String usuarioBuscado = nombreLimpio;
        return usuarios.stream().filter(u -> u.coincide(usuarioBuscado, clave)).findFirst();
    }
}
