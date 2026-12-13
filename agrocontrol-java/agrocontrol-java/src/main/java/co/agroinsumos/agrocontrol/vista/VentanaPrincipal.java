package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.modelo.Usuario;
import co.agroinsumos.agrocontrol.modelo.Vista;
import co.agroinsumos.agrocontrol.servicio.ReglaNegocioException;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.EnumMap;
import java.util.Map;

/**
 * Ventana única de la aplicación. Alterna entre la pantalla de inicio de
 * sesión y el área de trabajo (menú lateral, encabezado y vista activa),
 * igual que la página única del prototipo web.
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;
    private static final String TARJETA_LOGIN = "login";
    private static final String TARJETA_APP = "app";

    private final Sistema sistema;
    private final CardLayout pantallas = new CardLayout();
    private final JPanel raiz = new JPanel(pantallas);
    private final PanelLogin login;
    private final JPanel menu = new JPanel();
    private final JLabel infoUsuario = new JLabel();
    private final JLabel titulo = new JLabel();
    private final JLabel insigniaAlerta = new JLabel();
    private final JLabel notificacion = new JLabel();
    private final JButton restablecer = Estilo.boton("Restablecer datos demo", Estilo.TipoBoton.NORMAL);
    private final CardLayout vistas = new CardLayout();
    private final JPanel contenido = new JPanel(vistas);
    private final Map<Vista, PanelVista> paneles = new EnumMap<>(Vista.class);
    private final Timer temporizador;
    private Vista vistaActual = Vista.INICIO;

    /**
     * Crea la ventana y sus vistas.
     *
     * @param sistema fachada de servicios
     */
    public VentanaPrincipal(Sistema sistema) {
        super("AgroControl — Agroinsumos del Llano S.A.S.");
        this.sistema = sistema;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 800);
        setMinimumSize(new Dimension(1000, 650));
        setLocationRelativeTo(null);

        login = new PanelLogin(this::iniciarSesion);
        raiz.add(login, TARJETA_LOGIN);
        raiz.add(construirAreaTrabajo(), TARJETA_APP);
        setContentPane(raiz);

        JPanel velo = new JPanel() {
            private static final long serialVersionUID = 1L;

            @Override
            protected void paintComponent(java.awt.Graphics g) {
                g.setColor(new Color(0, 0, 0, 90));
                g.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        velo.setOpaque(false);
        setGlassPane(velo);

        temporizador = new Timer(3500, e -> notificacion.setVisible(false));
        temporizador.setRepeats(false);
    }

    /**
     * Construye el área de trabajo con menú lateral, encabezado y vistas.
     *
     * @return panel del área de trabajo
     */
    private JPanel construirAreaTrabajo() {
        paneles.put(Vista.INICIO, new PanelInicio(sistema, this));
        paneles.put(Vista.PRODUCTOS, new PanelProductos(sistema, this));
        paneles.put(Vista.INVENTARIO, new PanelInventario(sistema, this));
        paneles.put(Vista.PEDIDOS, new PanelPedidos(sistema, this));
        paneles.put(Vista.CLIENTES, new PanelClientes(sistema, this));
        paneles.put(Vista.REPORTES, new PanelReportes(sistema, this));
        paneles.forEach((vista, panel) -> contenido.add(panel, vista.name()));
        contenido.setBorder(Estilo.margen(20));
        contenido.setBackground(Estilo.FONDO);

        JPanel lateral = new JPanel(new BorderLayout());
        lateral.setBackground(Estilo.VERDE_OSCURO);
        lateral.setPreferredSize(new Dimension(230, 0));
        JLabel marca = new JLabel("AgroControl");
        marca.setFont(Estilo.fuente(Font.BOLD, 22));
        marca.setForeground(Color.WHITE);
        marca.setBorder(BorderFactory.createEmptyBorder(20, 20, 16, 20));
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setOpaque(false);

        JPanel pie = new JPanel();
        pie.setLayout(new BoxLayout(pie, BoxLayout.Y_AXIS));
        pie.setOpaque(false);
        pie.setBorder(Estilo.margen(16));
        infoUsuario.setForeground(new Color(0xC8E6C9));
        infoUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        JButton salir = Estilo.boton("Cerrar sesión", Estilo.TipoBoton.NORMAL);
        salir.addActionListener(e -> cerrarSesion());
        restablecer.addActionListener(e -> restablecerDatos());
        for (JButton b : new JButton[]{restablecer, salir}) {
            b.setAlignmentX(Component.LEFT_ALIGNMENT);
            b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        }
        pie.add(infoUsuario);
        pie.add(Box.createVerticalStrut(12));
        pie.add(restablecer);
        pie.add(Box.createVerticalStrut(8));
        pie.add(salir);

        lateral.add(marca, BorderLayout.NORTH);
        lateral.add(menu, BorderLayout.CENTER);
        lateral.add(pie, BorderLayout.SOUTH);

        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Color.WHITE);
        encabezado.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, Estilo.BORDE),
                BorderFactory.createEmptyBorder(14, 20, 14, 20)));
        titulo.setFont(Estilo.fuente(Font.BOLD, 20));
        titulo.setForeground(Estilo.TEXTO);
        insigniaAlerta.setOpaque(true);
        insigniaAlerta.setBackground(Estilo.ALERTA_FONDO);
        insigniaAlerta.setForeground(Estilo.PELIGRO);
        insigniaAlerta.setFont(Estilo.fuente(Font.BOLD, 13));
        insigniaAlerta.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        notificacion.setOpaque(true);
        notificacion.setFont(Estilo.fuente(Font.BOLD, 13));
        notificacion.setForeground(Color.WHITE);
        notificacion.setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));
        notificacion.setVisible(false);
        JPanel derecha = new JPanel();
        derecha.setLayout(new BoxLayout(derecha, BoxLayout.X_AXIS));
        derecha.setOpaque(false);
        derecha.add(notificacion);
        derecha.add(Box.createHorizontalStrut(10));
        derecha.add(insigniaAlerta);
        encabezado.add(titulo, BorderLayout.WEST);
        encabezado.add(derecha, BorderLayout.EAST);

        JPanel principal = new JPanel(new BorderLayout());
        principal.add(encabezado, BorderLayout.NORTH);
        principal.add(contenido, BorderLayout.CENTER);

        JPanel area = new JPanel(new BorderLayout());
        area.add(lateral, BorderLayout.WEST);
        area.add(principal, BorderLayout.CENTER);
        return area;
    }

    /**
     * Valida las credenciales y, si son correctas, muestra el panel principal.
     *
     * @param usuario usuario digitado
     * @param clave   contraseña digitada
     * @return {@code true} si la sesión se inició
     */
    private boolean iniciarSesion(String usuario, String clave) {
        boolean valido = sistema.iniciarSesion(usuario, clave);
        if (valido) {
            Usuario sesion = sistema.getSesion();
            infoUsuario.setText(String.format("<html><b style='color:white'>%s</b><br>%s</html>",
                    sesion.getNombre(), sesion.getRol().getEtiqueta()));
            restablecer.setVisible(sesion.getRol() == Rol.ADMINISTRADOR);
            pantallas.show(raiz, TARJETA_APP);
            navegar(Vista.INICIO);
        }
        return valido;
    }

    /**
     * Cierra la sesión y vuelve a la pantalla de inicio.
     */
    private void cerrarSesion() {
        sistema.cerrarSesion();
        pantallas.show(raiz, TARJETA_LOGIN);
    }

    /**
     * Restablece los datos de demostración previa confirmación.
     */
    private void restablecerDatos() {
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Restablecer todos los datos de demostración?",
                "Restablecer datos", JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            try {
                sistema.restablecerDatos();
                notificar("Datos restablecidos", false);
                navegar(Vista.INICIO);
            } catch (ReglaNegocioException e) {
                notificar(e.getMessage(), true);
            }
        }
    }

    /**
     * Cambia a la vista indicada si el perfil tiene permiso; si no, vuelve al
     * panel principal.
     *
     * @param vista vista destino
     */
    public void navegar(Vista vista) {
        Rol rol = sistema.getSesion().getRol();
        Vista destino = vista;
        if (!rol.puedeVer(vista)) {
            notificar("Su perfil no tiene acceso a esta sección", true);
            destino = Vista.INICIO;
        }
        vistaActual = destino;
        construirMenu(rol);
        titulo.setText(destino.getTitulo());
        vistas.show(contenido, destino.name());
        refrescar();
    }

    /**
     * Vuelve a dibujar la vista activa y el indicador de alertas.
     */
    public void refrescar() {
        int alertas = sistema.inventario().productosBajoMinimo().size();
        Rol rol = sistema.getSesion().getRol();
        boolean mostrar = alertas > 0 && rol != Rol.VENDEDOR;
        insigniaAlerta.setVisible(mostrar);
        if (mostrar) {
            insigniaAlerta.setText(String.format("Alerta: %d producto(s) bajo stock mínimo", alertas));
        }
        paneles.get(vistaActual).refrescar();
    }

    /**
     * Dibuja las opciones del menú permitidas para el rol.
     *
     * @param rol rol del usuario
     */
    private void construirMenu(Rol rol) {
        menu.removeAll();
        for (Vista vista : rol.getVistas()) {
            JLabel opcion = new JLabel(vista.getTitulo());
            opcion.setFont(Estilo.fuente(Font.BOLD, 14));
            opcion.setForeground(Color.WHITE);
            opcion.setOpaque(vista == vistaActual);
            opcion.setBackground(new Color(255, 255, 255, 40));
            if (vista == vistaActual) {
                opcion.setBackground(Estilo.VERDE);
            }
            opcion.setBorder(BorderFactory.createEmptyBorder(11, 22, 11, 20));
            opcion.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
            opcion.setHorizontalAlignment(SwingConstants.LEFT);
            opcion.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            opcion.addMouseListener(new MouseAdapter() {
                /**
                 * Navega a la vista al hacer clic.
                 *
                 * @param e evento del mouse
                 */
                @Override
                public void mouseClicked(MouseEvent e) {
                    navegar(vista);
                }
            });
            menu.add(opcion);
        }
        menu.revalidate();
        menu.repaint();
    }

    /**
     * Muestra un mensaje temporal en el encabezado (equivale al toast del
     * prototipo).
     *
     * @param mensaje texto
     * @param error   {@code true} para mostrarlo en rojo
     */
    public void notificar(String mensaje, boolean error) {
        notificacion.setText(mensaje);
        if (error) {
            notificacion.setBackground(Estilo.PELIGRO);
        } else {
            notificacion.setBackground(Estilo.VERDE);
        }
        notificacion.setVisible(true);
        temporizador.restart();
    }

    /**
     * Oscurece o aclara la ventana mientras hay un diálogo abierto.
     *
     * @param activo {@code true} para oscurecer
     */
    public void oscurecer(boolean activo) {
        getGlassPane().setVisible(activo);
    }

    /**
     * Devuelve la pantalla de inicio de sesión.
     *
     * @return panel de login
     */
    public PanelLogin getLogin() {
        return login;
    }

    /**
     * Devuelve el panel de una vista.
     *
     * @param vista vista
     * @return panel
     */
    public PanelVista getPanel(Vista vista) {
        return paneles.get(vista);
    }

    /**
     * Inicia sesión desde código (usado por el generador de pantallazos).
     *
     * @param usuario usuario
     * @param clave   contraseña
     * @return {@code true} si fue válido
     */
    public boolean entrar(String usuario, String clave) {
        return iniciarSesion(usuario, clave);
    }
}
