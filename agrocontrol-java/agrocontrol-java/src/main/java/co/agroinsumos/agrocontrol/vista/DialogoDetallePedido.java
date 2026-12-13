package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.CambioEstado;
import co.agroinsumos.agrocontrol.modelo.EstadoPedido;
import co.agroinsumos.agrocontrol.modelo.LineaPedido;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.servicio.Formato;
import co.agroinsumos.agrocontrol.servicio.ReglaNegocioException;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import java.awt.Dimension;
import java.awt.Font;
import java.util.List;
import java.util.function.Function;

/**
 * Detalle de un pedido: datos, líneas, historial y botones de cambio de
 * estado según el perfil del usuario.
 */
public class DialogoDetallePedido extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final transient Pedido pedido;

    /**
     * Crea el diálogo de detalle.
     *
     * @param ventana ventana principal
     * @param sistema fachada de servicios
     * @param pedido  pedido a mostrar
     */
    public DialogoDetallePedido(VentanaPrincipal ventana, Sistema sistema, Pedido pedido) {
        super(ventana, String.format("Pedido %s", pedido.getCodigo()));
        this.sistema = sistema;
        this.pedido = pedido;

        JLabel estado = new JLabel(pedido.getEstado().getEtiqueta());
        estado.setFont(Estilo.fuente(Font.BOLD, 15));
        estado.setForeground(CeldaRenderer.colorEstado(pedido.getEstado()));
        JLabel datos = new JLabel(String.format("<html>%s<br>Fecha: %s · Total: <b>%s</b></html>",
                sistema.pedidos().nombreCliente(pedido), Formato.fecha(pedido.getFecha()), Formato.pesos(pedido.total())));

        ModeloTabla<LineaPedido> modeloLineas = new ModeloTabla<>(List.of("Producto", "Cantidad", "Precio", "Subtotal"),
                List.<Function<LineaPedido, Object>>of(
                        l -> sistema.getBaseDatos().producto(l.getProductoId()).map(Producto::getDescripcion).orElse(""),
                        LineaPedido::getCantidad, l -> Formato.pesos(l.getPrecio()), l -> Formato.pesos(l.subtotal())),
                l -> false);
        modeloLineas.setFilas(pedido.getLineas());
        ModeloTabla<CambioEstado> modeloHistorial = new ModeloTabla<>(List.of("Fecha", "Estado", "Usuario"),
                List.<Function<CambioEstado, Object>>of(c -> Formato.fechaHora(c.getFecha()), CambioEstado::getEstado,
                        CambioEstado::getUsuario),
                c -> false);
        modeloHistorial.setFilas(pedido.getHistorial());

        Formulario form = new Formulario()
                .campo("Estado actual", estado, false)
                .campo("Cliente", datos, false)
                .fila(Estilo.tenue("Productos"))
                .fila(tablaCompacta(new JTable(modeloLineas), 120))
                .fila(Estilo.tenue("Historial de estados"))
                .fila(tablaCompacta(new JTable(modeloHistorial), 120));

        List<EstadoPedido> acciones = sistema.pedidos().transiciones(pedido, sistema.getSesion().getRol());
        JPanel panelAcciones = new JPanel();
        panelAcciones.setOpaque(false);
        for (EstadoPedido destino : acciones) {
            JButton boton;
            if (destino == EstadoPedido.ANULADO) {
                boton = Estilo.boton("Anular pedido", Estilo.TipoBoton.PELIGRO);
            } else {
                boton = Estilo.boton(String.format("Pasar a: %s", destino.getEtiqueta()), Estilo.TipoBoton.PRIMARIO);
            }
            boton.addActionListener(e -> cambiarEstado(destino));
            agregarBoton(boton);
        }
        if (acciones.isEmpty()) {
            form.fila(Estilo.tenue("No hay acciones disponibles para su perfil en este estado."));
        }
        montar(form, null);
    }

    /**
     * Envuelve una tabla con una altura fija.
     *
     * @param tabla tabla
     * @param alto  alto en píxeles
     * @return panel con desplazamiento
     */
    private JScrollPane tablaCompacta(JTable tabla, int alto) {
        JScrollPane scroll = Estilo.tabla(tabla);
        scroll.setPreferredSize(new Dimension(620, alto));
        scroll.setBorder(BorderFactory.createLineBorder(Estilo.BORDE));
        return scroll;
    }

    /**
     * Cambia el estado del pedido, pidiendo confirmación si es una anulación.
     *
     * @param destino estado destino
     */
    private void cambiarEstado(EstadoPedido destino) {
        boolean confirmado = true;
        if (destino == EstadoPedido.ANULADO) {
            confirmado = JOptionPane.showConfirmDialog(this, String.format("¿Anular el pedido %s?", pedido.getCodigo()),
                    "Anular pedido", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
        }
        if (confirmado) {
            try {
                Pedido actualizado = sistema.pedidos().cambiarEstado(pedido.getId(), destino, sistema.getSesion());
                dispose();
                ventana.notificar(String.format("%s: %s", actualizado.getCodigo(), destino.getEtiqueta()), false);
                ventana.refrescar();
                new DialogoDetallePedido(ventana, sistema, actualizado).setVisible(true);
            } catch (ReglaNegocioException e) {
                mostrarError(e.getMessage());
            }
        }
    }

    /**
     * No aplica: el detalle no tiene botón Guardar.
     *
     * @return cadena vacía
     */
    @Override
    protected String guardar() {
        return "";
    }
}
