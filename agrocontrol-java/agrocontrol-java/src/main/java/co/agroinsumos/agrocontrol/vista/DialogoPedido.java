package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Cliente;
import co.agroinsumos.agrocontrol.modelo.LineaPedido;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.servicio.Formato;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSpinner;
import javax.swing.JTable;
import javax.swing.SpinnerNumberModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * Captura de pedidos en una sola pantalla. Muestra la disponibilidad de cada
 * producto mientras se agrega y resalta en rojo las líneas que la superan,
 * para cumplir el criterio CA-02 (pedido en menos de 2 minutos).
 */
public class DialogoPedido extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final JComboBox<Cliente> cliente;
    private final JComboBox<Producto> producto;
    private final JSpinner cantidad = new JSpinner(new SpinnerNumberModel(1, 1, 9999, 1));
    private final JLabel disponible = Estilo.tenue(" ");
    private final JLabel total = new JLabel();
    private final List<LineaPedido> lineas = new ArrayList<>();
    private final ModeloTabla<LineaPedido> modelo;

    /**
     * Crea el diálogo de captura.
     *
     * @param ventana ventana principal
     * @param sistema fachada de servicios
     */
    public DialogoPedido(VentanaPrincipal ventana, Sistema sistema) {
        super(ventana, "Nuevo pedido");
        this.sistema = sistema;
        cliente = new JComboBox<>(sistema.getBaseDatos().getClientes().toArray(new Cliente[0]));
        producto = new JComboBox<>(sistema.productos().activos().toArray(new Producto[0]));
        cliente.setPreferredSize(new Dimension(420, 34));
        producto.setPreferredSize(new Dimension(320, 34));
        cantidad.setPreferredSize(new Dimension(80, 34));
        producto.addActionListener(e -> mostrarDisponible());

        modelo = new ModeloTabla<>(List.of("Producto", "Cantidad", "Disponible", "Precio", "Subtotal"),
                List.<Function<LineaPedido, Object>>of(this::descripcion, LineaPedido::getCantidad,
                        l -> disponibleDe(l.getProductoId()), l -> Formato.pesos(l.getPrecio()),
                        l -> Formato.pesos(l.subtotal())),
                l -> totalSolicitado(l.getProductoId()) > disponibleDe(l.getProductoId()));
        JTable tabla = new JTable(modelo);
        tabla.getColumnModel().getColumn(0).setPreferredWidth(280);
        JScrollPane scroll = Estilo.tabla(tabla);
        scroll.setPreferredSize(new Dimension(640, 170));
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));

        JButton agregar = Estilo.boton("Agregar", Estilo.TipoBoton.NORMAL);
        agregar.addActionListener(e -> agregarLinea());
        JButton quitar = Estilo.boton("Quitar última", Estilo.TipoBoton.NORMAL);
        quitar.addActionListener(e -> quitarLinea());
        JPanel linea = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        linea.setOpaque(false);
        linea.add(producto);
        linea.add(cantidad);
        linea.add(agregar);
        linea.add(quitar);

        total.setFont(Estilo.fuente(Font.BOLD, 18));
        total.setForeground(Estilo.VERDE_OSCURO);
        JPanel resumen = new JPanel(new BorderLayout());
        resumen.setOpaque(false);
        resumen.add(disponible, BorderLayout.WEST);
        resumen.add(total, BorderLayout.EAST);

        Formulario form = new Formulario()
                .campo("Cliente", cliente, true)
                .campo("Producto y cantidad", linea, true)
                .fila(scroll)
                .fila(resumen);
        mostrarDisponible();
        actualizarTotal();
        montar(form, "Registrar pedido");
    }

    /**
     * Devuelve la descripción del producto de una línea.
     *
     * @param linea línea
     * @return descripción
     */
    private String descripcion(LineaPedido linea) {
        return sistema.getBaseDatos().producto(linea.getProductoId()).map(Producto::getDescripcion).orElse("");
    }

    /**
     * Devuelve lo disponible para vender de un producto.
     *
     * @param productoId producto
     * @return disponible
     */
    private int disponibleDe(int productoId) {
        return sistema.inventario().disponible(productoId);
    }

    /**
     * Suma lo que ya se pidió de un producto en este formulario.
     *
     * @param productoId producto
     * @return cantidad solicitada
     */
    private int totalSolicitado(int productoId) {
        int suma = 0;
        for (LineaPedido l : lineas) {
            if (l.getProductoId() == productoId) {
                suma += l.getCantidad();
            }
        }
        return suma;
    }

    /**
     * Muestra la disponibilidad del producto seleccionado.
     */
    private void mostrarDisponible() {
        Producto seleccionado = (Producto) producto.getSelectedItem();
        if (seleccionado != null) {
            disponible.setText(String.format("Disponible de %s: %d %s(s)", seleccionado.getCodigo(),
                    disponibleDe(seleccionado.getId()), seleccionado.getUnidad().toLowerCase()));
        }
    }

    /**
     * Agrega una línea con el producto y la cantidad seleccionados.
     */
    private void agregarLinea() {
        Producto seleccionado = (Producto) producto.getSelectedItem();
        if (seleccionado != null) {
            lineas.add(new LineaPedido(seleccionado.getId(), (Integer) cantidad.getValue(), seleccionado.getPrecio()));
            modelo.setFilas(lineas);
            actualizarTotal();
            boolean excede = totalSolicitado(seleccionado.getId()) > disponibleDe(seleccionado.getId());
            if (excede) {
                mostrarError(String.format("%s: la cantidad supera lo disponible", seleccionado.getDescripcion()));
            } else {
                mostrarError(" ");
            }
        }
    }

    /**
     * Quita la última línea agregada.
     */
    private void quitarLinea() {
        if (!lineas.isEmpty()) {
            lineas.remove(lineas.size() - 1);
            modelo.setFilas(lineas);
            actualizarTotal();
            mostrarError(" ");
        }
    }

    /**
     * Recalcula el total del pedido.
     */
    private void actualizarTotal() {
        double suma = 0;
        for (LineaPedido l : lineas) {
            suma += l.subtotal();
        }
        total.setText(String.format("Total: %s", Formato.pesos(suma)));
    }

    /**
     * Prepara el formulario con datos de ejemplo (usado por el generador de
     * pantallazos).
     *
     * @param clienteIndice índice del cliente
     * @param productoId    producto
     * @param unidades      cantidad
     */
    public void agregarEjemplo(int clienteIndice, int productoId, int unidades) {
        cliente.setSelectedIndex(clienteIndice);
        for (int i = 0; i < producto.getItemCount(); i++) {
            if (producto.getItemAt(i).getId() == productoId) {
                producto.setSelectedIndex(i);
            }
        }
        cantidad.setValue(unidades);
        agregarLinea();
    }

    /**
     * Ejecuta el guardado desde código (usado por el generador de pantallazos).
     *
     * @return pedido registrado o el mensaje de error
     */
    public String registrarDesdeCodigo() {
        String resultado;
        try {
            resultado = guardar();
        } catch (co.agroinsumos.agrocontrol.servicio.ReglaNegocioException e) {
            mostrarError(e.getMessage());
            resultado = e.getMessage();
        }
        return resultado;
    }

    /**
     * Registra el pedido validando la disponibilidad en el servicio.
     *
     * @return mensaje de confirmación con el código asignado
     */
    @Override
    protected String guardar() {
        Cliente seleccionado = (Cliente) cliente.getSelectedItem();
        int clienteId = 0;
        if (seleccionado != null) {
            clienteId = seleccionado.getId();
        }
        Pedido pedido = sistema.pedidos().registrar(clienteId, lineas, sistema.getSesion());
        return String.format("Pedido %s registrado", pedido.getCodigo());
    }
}
