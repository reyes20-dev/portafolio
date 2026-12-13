package co.agroinsumos.agrocontrol.vista;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.JTableHeader;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.util.Arrays;
import java.util.List;

/**
 * Paleta, tipografía y fábrica de componentes. Traslada a Swing las variables
 * de color y las clases CSS del prototipo web (styles.css), para que la
 * aplicación de escritorio conserve la misma identidad visual.
 */
public final class Estilo {

    /** Verde principal (--green). */
    public static final Color VERDE = new Color(0x2E7D32);
    /** Verde oscuro del menú (--green-dark). */
    public static final Color VERDE_OSCURO = new Color(0x1B5E20);
    /** Verde suave para fondos de ayuda (--green-soft). */
    public static final Color VERDE_SUAVE = new Color(0xE8F5E9);
    /** Fondo general (--bg). */
    public static final Color FONDO = new Color(0xF4F6F3);
    /** Color del texto (--text). */
    public static final Color TEXTO = new Color(0x1F2A1F);
    /** Texto secundario (--muted). */
    public static final Color TENUE = new Color(0x667066);
    /** Bordes (--border). */
    public static final Color BORDE = new Color(0xDFE5DC);
    /** Rojo de error y alerta (--danger). */
    public static final Color PELIGRO = new Color(0xC62828);
    /** Fondo de filas en alerta. */
    public static final Color ALERTA_FONDO = new Color(0xFDECEA);
    /** Naranja (--warn). */
    public static final Color NARANJA = new Color(0xEF6C00);
    /** Azul (--info). */
    public static final Color AZUL = new Color(0x1565C0);
    /** Morado de estado despachado. */
    public static final Color MORADO = new Color(0x6A1B9A);

    /** Familia tipográfica elegida según las fuentes instaladas. */
    public static final String FAMILIA = elegirFamilia();

    /**
     * Constructor privado: clase de utilidad.
     */
    private Estilo() {
    }

    /**
     * Elige la primera fuente disponible de una lista de preferencia.
     *
     * @return nombre de la familia tipográfica
     */
    private static String elegirFamilia() {
        List<String> instaladas = Arrays.asList(
                GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames());
        String elegida = Font.SANS_SERIF;
        for (String candidata : List.of("Segoe UI", "Noto Sans", "Fira Sans", "DejaVu Sans")) {
            if (instaladas.contains(candidata) && Font.SANS_SERIF.equals(elegida)) {
                elegida = candidata;
            }
        }
        return elegida;
    }

    /**
     * Devuelve la fuente de la aplicación.
     *
     * @param estilo {@link Font#PLAIN} o {@link Font#BOLD}
     * @param tamano tamaño en puntos
     * @return fuente
     */
    public static Font fuente(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }

    /**
     * Ajusta los valores por defecto de Swing a la paleta del sistema.
     */
    public static void aplicar() {
        Font base = fuente(Font.PLAIN, 14);
        for (String clave : List.of("Label.font", "Button.font", "TextField.font", "PasswordField.font",
                "ComboBox.font", "CheckBox.font", "Table.font", "TableHeader.font", "Spinner.font",
                "OptionPane.messageFont", "OptionPane.buttonFont", "TextArea.font", "List.font")) {
            UIManager.put(clave, base);
        }
        UIManager.put("Panel.background", FONDO);
        UIManager.put("OptionPane.background", Color.WHITE);
        UIManager.put("Table.selectionBackground", VERDE_SUAVE);
        UIManager.put("Table.selectionForeground", TEXTO);
        UIManager.put("ComboBox.background", Color.WHITE);
        UIManager.put("ComboBox.selectionBackground", VERDE_SUAVE);
        UIManager.put("ComboBox.selectionForeground", TEXTO);
        UIManager.put("CheckBox.background", Color.WHITE);
        UIManager.put("Button.focus", new Color(0, 0, 0, 0));
    }

    /**
     * Crea un botón con el estilo del prototipo.
     *
     * @param texto texto del botón
     * @param tipo  apariencia
     * @return botón
     */
    public static JButton boton(String texto, TipoBoton tipo) {
        JButton boton = new JButton(texto);
        boton.setFont(fuente(Font.BOLD, 13));
        boton.setFocusPainted(false);
        boton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        boton.setContentAreaFilled(false);
        boton.setOpaque(true);
        Color fondo = Color.WHITE;
        Color colorTexto = TEXTO;
        Color borde = BORDE;
        if (tipo == TipoBoton.PRIMARIO) {
            fondo = VERDE;
            colorTexto = Color.WHITE;
            borde = VERDE;
        } else if (tipo == TipoBoton.PELIGRO) {
            fondo = PELIGRO;
            colorTexto = Color.WHITE;
            borde = PELIGRO;
        }
        boton.setBackground(fondo);
        boton.setForeground(colorTexto);
        boton.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(borde, 1, true),
                BorderFactory.createEmptyBorder(7, 14, 7, 14)));
        return boton;
    }

    /**
     * Crea una tarjeta blanca con título (clase CSS {@code .panel}).
     *
     * @param titulo    título, o {@code null} para no mostrarlo
     * @param contenido componente interno
     * @return panel tarjeta
     */
    public static JPanel tarjeta(String titulo, JComponent contenido) {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(BORDE, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        if (titulo != null) {
            JLabel etiqueta = new JLabel(titulo);
            etiqueta.setFont(fuente(Font.BOLD, 15));
            etiqueta.setForeground(TEXTO);
            panel.add(etiqueta, BorderLayout.NORTH);
        }
        panel.add(contenido, BorderLayout.CENTER);
        return panel;
    }

    /**
     * Configura una tabla con el aspecto del prototipo y la envuelve en un
     * panel con barra de desplazamiento.
     *
     * @param tabla tabla a configurar
     * @return panel con desplazamiento
     */
    public static JScrollPane tabla(JTable tabla) {
        tabla.setRowHeight(30);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(BORDE);
        tabla.setFillsViewportHeight(true);
        tabla.setBackground(Color.WHITE);
        tabla.setDefaultRenderer(Object.class, new CeldaRenderer());
        JTableHeader encabezado = tabla.getTableHeader();
        encabezado.setFont(fuente(Font.BOLD, 13));
        encabezado.setBackground(new Color(0xF7F9F6));
        encabezado.setForeground(TENUE);
        encabezado.setReorderingAllowed(false);
        encabezado.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, BORDE));
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setBorder(BorderFactory.createEmptyBorder());
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    /**
     * Borde vacío con el margen indicado.
     *
     * @param margen margen en píxeles
     * @return borde
     */
    public static Border margen(int margen) {
        return BorderFactory.createEmptyBorder(margen, margen, margen, margen);
    }

    /**
     * Crea una etiqueta de texto secundario.
     *
     * @param texto texto
     * @return etiqueta
     */
    public static JLabel tenue(String texto) {
        JLabel etiqueta = new JLabel(texto);
        etiqueta.setForeground(TENUE);
        etiqueta.setFont(fuente(Font.BOLD, 12));
        return etiqueta;
    }

    /**
     * Apariencias de botón disponibles.
     */
    public enum TipoBoton {
        /** Botón blanco con borde. */
        NORMAL,
        /** Botón verde de acción principal. */
        PRIMARIO,
        /** Botón rojo de acción destructiva. */
        PELIGRO
    }
}
