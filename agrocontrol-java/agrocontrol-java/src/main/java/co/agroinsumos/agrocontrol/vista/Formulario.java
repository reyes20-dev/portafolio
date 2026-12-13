package co.agroinsumos.agrocontrol.vista;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/**
 * Rejilla de dos columnas para los formularios de los diálogos (clase CSS
 * {@code .form-grid}).
 */
public class Formulario extends JPanel {

    private static final long serialVersionUID = 1L;

    private int fila;
    private int columna;

    /**
     * Crea un formulario vacío.
     */
    public Formulario() {
        super(new GridBagLayout());
        setBackground(Color.WHITE);
    }

    /**
     * Agrega un campo con su etiqueta.
     *
     * @param etiqueta  texto de la etiqueta
     * @param campo     componente de entrada
     * @param anchoDoble si ocupa las dos columnas
     * @return el mismo formulario
     */
    public Formulario campo(String etiqueta, JComponent campo, boolean anchoDoble) {
        if (anchoDoble && columna == 1) {
            fila++;
            columna = 0;
        }
        JPanel grupo = new JPanel();
        grupo.setLayout(new BoxLayout(grupo, BoxLayout.Y_AXIS));
        grupo.setOpaque(false);
        JLabel label = Estilo.tenue(etiqueta);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        campo.setAlignmentX(Component.LEFT_ALIGNMENT);
        if (campo instanceof JTextField) {
            campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1, true),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)));
        }
        grupo.add(label);
        grupo.add(Box.createVerticalStrut(4));
        grupo.add(campo);

        GridBagConstraints c = new GridBagConstraints();
        c.gridx = columna;
        c.gridy = fila;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 12, 12);
        if (anchoDoble) {
            c.gridwidth = 2;
            fila++;
            columna = 0;
        } else if (columna == 0) {
            columna = 1;
        } else {
            columna = 0;
            fila++;
        }
        add(grupo, c);
        return this;
    }

    /**
     * Agrega un componente que ocupa toda la fila, sin etiqueta.
     *
     * @param componente componente
     * @return el mismo formulario
     */
    public Formulario fila(JComponent componente) {
        if (columna == 1) {
            fila++;
            columna = 0;
        }
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 0;
        c.gridy = fila;
        c.gridwidth = 2;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(0, 0, 12, 12);
        add(componente, c);
        fila++;
        return this;
    }
}
