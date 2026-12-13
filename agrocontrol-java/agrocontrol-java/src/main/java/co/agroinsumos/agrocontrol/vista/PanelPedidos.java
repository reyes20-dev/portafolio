package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.EstadoPedido;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.servicio.Formato;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Function;

/**
 * Listado de pedidos con filtros por estado y texto. El vendedor y el
 * administrador capturan pedidos; el bodeguero los ve en orden de llegada.
 */
public class PanelPedidos extends PanelVista {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Object> estado = new JComboBox<>();
    private final JTextField texto = new JTextField(18);
    private final JButton nuevo = Estilo.boton("+ Nuevo pedido", Estilo.TipoBoton.PRIMARIO);
    private final ModeloTabla<Pedido> modelo;
    private final JTable tabla;

    /**
     * Crea la vista de pedidos.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    public PanelPedidos(Sistema sistema, VentanaPrincipal ventana) {
        super(sistema, ventana);
        estado.addItem("Todos");
        for (EstadoPedido e : EstadoPedido.values()) {
            estado.addItem(e);
        }
        estado.setPreferredSize(new Dimension(170, 34));
        texto.setPreferredSize(new Dimension(220, 34));
        modelo = new ModeloTabla<>(List.of("Pedido", "Fecha", "Cliente", "Productos", "Estado", "Total"),
                List.<Function<Pedido, Object>>of(Pedido::getCodigo, p -> Formato.fecha(p.getFecha()),
                        p -> sistema.pedidos().nombreCliente(p), p -> p.getLineas().size(), Pedido::getEstado,
                        p -> Formato.pesos(p.total())),
                p -> false);
        tabla = new JTable(modelo);
        tabla.getColumnModel().getColumn(2).setPreferredWidth(260);
        tabla.addMouseListener(new MouseAdapter() {
            /**
             * Abre el detalle del pedido con doble clic.
             *
             * @param e evento del mouse
             */
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    verDetalle(modelo.getFila(tabla.convertRowIndexToModel(tabla.getSelectedRow())));
                }
            }
        });
        estado.addActionListener(e -> refrescar());
        texto.addActionListener(e -> refrescar());
        nuevo.addActionListener(e -> new DialogoPedido(ventana, sistema).setVisible(true));
        add(new BarraHerramientas().filtro("Estado", estado).filtro("Buscar", texto).accion(nuevo), BorderLayout.NORTH);
        add(Estilo.tarjeta(null, Estilo.tabla(tabla)), BorderLayout.CENTER);
        add(Estilo.tenue("Doble clic sobre un pedido para ver el detalle, el historial y cambiar su estado."),
                BorderLayout.SOUTH);
    }

    /**
     * Abre el detalle de un pedido.
     *
     * @param pedido pedido
     */
    public void verDetalle(Pedido pedido) {
        new DialogoDetallePedido(ventana, sistema, pedido).setVisible(true);
    }

    /**
     * Selecciona un estado en el filtro (usado por el generador de pantallazos).
     *
     * @param filtro estado a mostrar, o {@code null} para todos
     */
    public void filtrar(EstadoPedido filtro) {
        if (filtro == null) {
            estado.setSelectedIndex(0);
        } else {
            estado.setSelectedItem(filtro);
        }
    }

    /**
     * Aplica los filtros y recarga la tabla.
     */
    @Override
    public void refrescar() {
        EstadoPedido filtro = null;
        if (estado.getSelectedItem() instanceof EstadoPedido) {
            filtro = (EstadoPedido) estado.getSelectedItem();
        }
        nuevo.setVisible(puede(Rol.ADMINISTRADOR, Rol.VENDEDOR));
        modelo.setFilas(sistema.pedidos().buscar(filtro, texto.getText(), sistema.getSesion().getRol()));
    }
}
