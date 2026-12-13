package co.agroinsumos.agrocontrol.vista;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagLayout;
import java.util.function.BiPredicate;

/**
 * Pantalla de inicio de sesión: fondo degradado verde y tarjeta central con
 * los usuarios de prueba (equivale a {@code #login-view} del prototipo).
 */
public class PanelLogin extends JPanel {

    private static final long serialVersionUID = 1L;

    private final JTextField campoUsuario = new JTextField(18);
    private final JPasswordField campoClave = new JPasswordField(18);
    private final JLabel error = new JLabel("Usuario o contraseña incorrectos");

    /**
     * Crea la pantalla de inicio de sesión.
     *
     * @param autenticar función que recibe usuario y clave y devuelve si son válidos
     */
    public PanelLogin(BiPredicate<String, String> autenticar) {
        super(new GridBagLayout());
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1, true),
                Estilo.margen(30)));

        JLabel marca = new JLabel("AgroControl");
        marca.setFont(Estilo.fuente(Font.BOLD, 30));
        marca.setForeground(Estilo.VERDE_OSCURO);
        JLabel subtitulo = new JLabel("Agroinsumos del Llano S.A.S. · Cabuyaro, Meta");
        subtitulo.setForeground(Estilo.TENUE);

        error.setForeground(Estilo.PELIGRO);
        error.setVisible(false);

        JButton ingresar = Estilo.boton("Ingresar", Estilo.TipoBoton.PRIMARIO);
        ingresar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        Runnable accion = () -> {
            boolean valido = autenticar.test(campoUsuario.getText(), new String(campoClave.getPassword()));
            error.setVisible(!valido);
            if (valido) {
                campoUsuario.setText("");
                campoClave.setText("");
            }
        };
        ingresar.addActionListener(e -> accion.run());
        campoClave.addActionListener(e -> accion.run());

        JPanel demo = new JPanel();
        demo.setLayout(new BoxLayout(demo, BoxLayout.Y_AXIS));
        demo.setBackground(Estilo.VERDE_SUAVE);
        demo.setBorder(Estilo.margen(10));
        demo.add(etiquetaDemo("<b>Usuarios de prueba</b>"));
        demo.add(etiquetaDemo("<b>admin</b> / admin123 — Administrador"));
        demo.add(etiquetaDemo("<b>vendedor</b> / vend123 — Vendedor"));
        demo.add(etiquetaDemo("<b>bodega</b> / bod123 — Bodeguero"));

        for (Component c : new Component[]{marca, subtitulo, Box.createVerticalStrut(18), Estilo.tenue("Usuario"),
                campoUsuario, Box.createVerticalStrut(10), Estilo.tenue("Contraseña"), campoClave,
                Box.createVerticalStrut(8), error, Box.createVerticalStrut(10), ingresar, Box.createVerticalStrut(16), demo}) {
            ((javax.swing.JComponent) c).setAlignmentX(Component.LEFT_ALIGNMENT);
            tarjeta.add(c);
        }
        for (JTextField campo : new JTextField[]{campoUsuario, campoClave}) {
            campo.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
            campo.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1, true),
                    BorderFactory.createEmptyBorder(6, 10, 6, 10)));
        }
        tarjeta.setPreferredSize(new Dimension(400, 470));
        add(tarjeta);
    }

    /**
     * Crea una línea del recuadro de usuarios de prueba.
     *
     * @param html texto con formato HTML básico
     * @return etiqueta
     */
    private JLabel etiquetaDemo(String html) {
        JLabel etiqueta = new JLabel(String.format("<html><span style='color:#1b5e20'>%s</span></html>", html));
        etiqueta.setFont(Estilo.fuente(Font.PLAIN, 13));
        etiqueta.setForeground(Estilo.TENUE);
        return etiqueta;
    }

    /**
     * Llena los campos de usuario y contraseña (útil para demostraciones).
     *
     * @param usuario usuario
     * @param clave   contraseña
     */
    public void llenar(String usuario, String clave) {
        campoUsuario.setText(usuario);
        campoClave.setText(clave);
    }

    /**
     * Pinta el fondo con un degradado verde (linear-gradient del CSS).
     *
     * @param g contexto gráfico
     */
    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g;
        g2.setPaint(new GradientPaint(0, 0, Estilo.VERDE_OSCURO, getWidth(), getHeight(), new Color(0x558B2F)));
        g2.fillRect(0, 0, getWidth(), getHeight());
    }
}
