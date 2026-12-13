package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JPanel;
import java.awt.BorderLayout;

/**
 * Clase base de las vistas del menú. Cada módulo hereda de ella y define
 * cómo se redibuja con {@link #refrescar()} (polimorfismo: la ventana
 * principal no necesita saber qué vista está mostrando).
 */
public abstract class PanelVista extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Fachada de servicios. */
    protected final Sistema sistema;
    /** Ventana contenedora, para notificaciones y navegación. */
    protected final VentanaPrincipal ventana;

    /**
     * Crea la vista.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    protected PanelVista(Sistema sistema, VentanaPrincipal ventana) {
        super(new BorderLayout(0, 14));
        this.sistema = sistema;
        this.ventana = ventana;
        setBackground(Estilo.FONDO);
    }

    /**
     * Vuelve a cargar los datos de la vista.
     */
    public abstract void refrescar();

    /**
     * Indica si el usuario en sesión tiene alguno de los roles dados.
     *
     * @param roles roles permitidos
     * @return {@code true} si tiene permiso
     */
    protected boolean puede(Rol... roles) {
        boolean permitido = false;
        if (sistema.getSesion() != null) {
            for (Rol rol : roles) {
                permitido = permitido || sistema.getSesion().getRol() == rol;
            }
        }
        return permitido;
    }
}
