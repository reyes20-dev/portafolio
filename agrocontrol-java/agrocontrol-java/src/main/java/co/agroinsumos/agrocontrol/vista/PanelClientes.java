package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Cliente;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JButton;
import javax.swing.JTable;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Function;

/**
 * Listado y registro de clientes (productores).
 */
public class PanelClientes extends PanelVista {

    private static final long serialVersionUID = 1L;

    private final JTextField texto = new JTextField(22);
    private final ModeloTabla<Cliente> modelo;

    /**
     * Crea la vista de clientes.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    public PanelClientes(Sistema sistema, VentanaPrincipal ventana) {
        super(sistema, ventana);
        modelo = new ModeloTabla<>(
                List.of("Documento", "Nombre / finca", "Teléfono", "Vereda", "Municipio", "Pedidos"),
                List.<Function<Cliente, Object>>of(Cliente::getDocumento, Cliente::getNombre, Cliente::getTelefono,
                        Cliente::getVereda, Cliente::getMunicipio, c -> sistema.clientes().numeroPedidos(c.getId())),
                c -> false);
        JTable tabla = new JTable(modelo);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabla.addMouseListener(new MouseAdapter() {
            /**
             * Abre la edición con doble clic.
             *
             * @param e evento del mouse
             */
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tabla.getSelectedRow() >= 0) {
                    Cliente cliente = modelo.getFila(tabla.convertRowIndexToModel(tabla.getSelectedRow()));
                    new DialogoCliente(ventana, sistema, cliente).setVisible(true);
                }
            }
        });
        texto.setPreferredSize(new Dimension(260, 34));
        texto.addActionListener(e -> refrescar());
        texto.addKeyListener(new java.awt.event.KeyAdapter() {
            @Override
            public void keyReleased(java.awt.event.KeyEvent e) {
                refrescar();
            }
        });
        JButton nuevo = Estilo.boton("+ Nuevo cliente", Estilo.TipoBoton.PRIMARIO);
        nuevo.addActionListener(e -> new DialogoCliente(ventana, sistema, null).setVisible(true));
        add(new BarraHerramientas().filtro("Buscar", texto).accion(nuevo), BorderLayout.NORTH);
        add(Estilo.tarjeta(null, Estilo.tabla(tabla)), BorderLayout.CENTER);
        add(Estilo.tenue("Doble clic sobre un cliente para editarlo."), BorderLayout.SOUTH);
    }

    /**
     * Aplica el filtro y recarga la tabla.
     */
    @Override
    public void refrescar() {
        modelo.setFilas(sistema.clientes().buscar(texto.getText()));
    }

    /**
     * Escribe un texto en el buscador (usado por el generador de pantallazos).
     *
     * @param valor texto a buscar
     */
    public void buscar(String valor) {
        texto.setText(valor);
        refrescar();
    }
}
