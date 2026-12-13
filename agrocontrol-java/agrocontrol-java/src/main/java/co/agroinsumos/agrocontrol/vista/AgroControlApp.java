package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.datos.ArchivoPersistencia;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.SwingUtilities;
import java.nio.file.Path;

/**
 * Punto de entrada de AgroControl, versión de escritorio en Java.
 */
public final class AgroControlApp {

    /** Archivo donde se guardan los datos, en la carpeta del usuario. */
    public static final Path ARCHIVO_DATOS = Path.of(System.getProperty("user.home"), "agrocontrol.dat");

    /**
     * Constructor privado: clase de arranque.
     */
    private AgroControlApp() {
    }

    /**
     * Inicia la aplicación en el hilo de eventos de Swing.
     *
     * @param args argumentos de línea de comandos (no se usan)
     */
    public static void main(String[] args) {
        System.setProperty("swing.aatext", "true");
        System.setProperty("awt.useSystemAAFontSettings", "lcd");
        SwingUtilities.invokeLater(() -> {
            Estilo.aplicar();
            Sistema sistema = new Sistema(new ArchivoPersistencia(ARCHIVO_DATOS));
            new VentanaPrincipal(sistema).setVisible(true);
        });
    }
}
