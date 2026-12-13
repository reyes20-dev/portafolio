package co.agroinsumos.agrocontrol.vista;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;

/**
 * Barra de filtros y botones que va encima de cada tabla (clase CSS
 * {@code .toolbar}).
 */
public class BarraHerramientas extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
    private final JPanel derecha = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

    /**
     * Crea una barra vacía.
     */
    public BarraHerramientas() {
        setLayout(new BoxLayout(this, BoxLayout.X_AXIS));
        setOpaque(false);
        izquierda.setOpaque(false);
        derecha.setOpaque(false);
        add(izquierda);
        add(Box.createHorizontalGlue());
        add(derecha);
    }

    /**
     * Agrega un filtro con su etiqueta a la izquierda.
     *
     * @param etiqueta  texto de la etiqueta
     * @param campo     componente de entrada
     * @return la misma barra, para encadenar llamadas
     */
    public BarraHerramientas filtro(String etiqueta, JComponent campo) {
        JPanel grupo = new JPanel();
        grupo.setLayout(new BoxLayout(grupo, BoxLayout.Y_AXIS));
        grupo.setOpaque(false);
        javax.swing.JLabel label = Estilo.tenue(etiqueta);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setBackground(Color.WHITE);
        if (campo instanceof javax.swing.JTextField) {
            campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1, true),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        }
        grupo.add(label);
        grupo.add(Box.createVerticalStrut(4));
        grupo.add(campo);
        izquierda.add(grupo);
        return this;
    }

    /**
     * Agrega un botón o componente a la derecha.
     *
     * @param componente componente
     * @return la misma barra
     */
    public BarraHerramientas accion(JComponent componente) {
        derecha.add(componente);
        return this;
    }
}
