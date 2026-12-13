package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.servicio.ReglaNegocioException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;

/**
 * Ventana modal base de los formularios (equivale a {@code #modal} del
 * prototipo). Las subclases implementan {@link #guardar()}; si este lanza
 * una {@link ReglaNegocioException}, el mensaje se muestra dentro del
 * diálogo y no se cierra.
 */
public abstract class DialogoBase extends JDialog {

    private static final long serialVersionUID = 1L;

    /** Ventana principal, para notificar y refrescar. */
    protected final VentanaPrincipal ventana;
    private final JLabel error = new JLabel(" ");
    private final JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    /**
     * Crea el diálogo.
     *
     * @param ventana ventana propietaria
     * @param titulo  título del diálogo
     */
    protected DialogoBase(VentanaPrincipal ventana, String titulo) {
        super(ventana, titulo, true);
        this.ventana = ventana;
        getContentPane().setBackground(Color.WHITE);
        getRootPane().setBorder(BorderFactory.createLineBorder(new Color(0xB0B8AD)));
        setLayout(new BorderLayout());
        JLabel encabezado = new JLabel(titulo);
        encabezado.setFont(Estilo.fuente(Font.BOLD, 18));
        encabezado.setBorder(BorderFactory.createEmptyBorder(18, 20, 10, 20));
        add(encabezado, BorderLayout.NORTH);
        error.setForeground(Estilo.PELIGRO);
        error.setFont(Estilo.fuente(Font.BOLD, 13));
        botones.setOpaque(false);
        JPanel pie = new JPanel(new BorderLayout(0, 8));
        pie.setBackground(Color.WHITE);
        pie.setBorder(BorderFactory.createEmptyBorder(0, 20, 18, 20));
        pie.add(error, BorderLayout.NORTH);
        pie.add(botones, BorderLayout.EAST);
        add(pie, BorderLayout.SOUTH);
    }

    /**
     * Coloca el contenido central y agrega los botones Cancelar y Guardar.
     *
     * @param contenido   componente central
     * @param textoGuardar texto del botón principal, o {@code null} para solo mostrar Cerrar
     */
    protected void montar(JComponent contenido, String textoGuardar) {
        contenido.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 8));
        add(contenido, BorderLayout.CENTER);
        if (textoGuardar != null) {
            JButton cancelar = Estilo.boton("Cancelar", Estilo.TipoBoton.NORMAL);
            cancelar.addActionListener(e -> dispose());
            JButton guardar = Estilo.boton(textoGuardar, Estilo.TipoBoton.PRIMARIO);
            guardar.addActionListener(e -> intentarGuardar());
            botones.add(cancelar);
            botones.add(guardar);
            getRootPane().setDefaultButton(guardar);
        } else {
            JButton cerrar = Estilo.boton("Cerrar", Estilo.TipoBoton.NORMAL);
            cerrar.addActionListener(e -> dispose());
            botones.add(cerrar);
        }
        pack();
        setLocationRelativeTo(ventana);
    }

    /**
     * Muestra u oculta el diálogo oscureciendo la ventana de fondo, como el
     * fondo semitransparente del modal web.
     *
     * @param visible {@code true} para mostrar
     */
    @Override
    public void setVisible(boolean visible) {
        if (visible) {
            ventana.oscurecer(true);
        }
        super.setVisible(visible);
    }

    /**
     * Cierra el diálogo y quita el oscurecimiento de la ventana.
     */
    @Override
    public void dispose() {
        ventana.oscurecer(false);
        super.dispose();
    }

    /**
     * Agrega un botón adicional a la barra inferior.
     *
     * @param boton botón
     */
    protected void agregarBoton(JButton boton) {
        botones.add(boton, 0);
    }

    /**
     * Ejecuta {@link #guardar()} y muestra el error si alguna regla falla.
     */
    private void intentarGuardar() {
        try {
            String mensaje = guardar();
            dispose();
            ventana.notificar(mensaje, false);
            ventana.refrescar();
        } catch (ReglaNegocioException e) {
            mostrarError(e.getMessage());
        } catch (NumberFormatException e) {
            mostrarError("Revise los campos numéricos");
        }
    }

    /**
     * Muestra un mensaje de error dentro del diálogo.
     *
     * @param mensaje texto del error
     */
    protected void mostrarError(String mensaje) {
        error.setText(mensaje);
    }

    /**
     * Guarda los datos del formulario.
     *
     * @return mensaje de confirmación para el usuario
     * @throws ReglaNegocioException si los datos violan una regla de negocio
     */
    protected abstract String guardar();
}
