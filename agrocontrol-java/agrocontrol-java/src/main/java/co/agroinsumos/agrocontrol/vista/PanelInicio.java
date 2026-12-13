package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.servicio.Formato;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Function;

/**
 * Panel principal: cuatro indicadores, productos en alerta y pedidos
 * recientes.
 */
public class PanelInicio extends PanelVista {

    private static final long serialVersionUID = 1L;

    private final JLabel productosActivos = new JLabel();
    private final JLabel pedidosPendientes = new JLabel();
    private final JLabel ventas = new JLabel();
    private final JLabel alertas = new JLabel();
    private final JPanel tarjetaAlertas;
    private final ModeloTabla<Producto> modeloAlertas;
    private final ModeloTabla<Pedido> modeloRecientes;

    /**
     * Crea el panel principal.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    public PanelInicio(Sistema sistema, VentanaPrincipal ventana) {
        super(sistema, ventana);
        JPanel indicadores = new JPanel(new GridLayout(1, 4, 14, 0));
        indicadores.setOpaque(false);
        indicadores.add(indicador("Productos activos", productosActivos));
        indicadores.add(indicador("Pedidos pendientes", pedidosPendientes));
        indicadores.add(indicador("Ventas últimos 30 días", ventas));
        tarjetaAlertas = indicador("Alertas de stock", alertas);
        indicadores.add(tarjetaAlertas);

        modeloAlertas = new ModeloTabla<>(List.of("Código", "Producto", "Existencias", "Stock mínimo"),
                List.<Function<Producto, Object>>of(Producto::getCodigo, Producto::getDescripcion,
                        p -> sistema.inventario().existencias(p.getId()), Producto::getStockMinimo),
                p -> true);
        modeloRecientes = new ModeloTabla<>(List.of("Pedido", "Fecha", "Cliente", "Estado", "Total"),
                List.<Function<Pedido, Object>>of(Pedido::getCodigo, p -> Formato.fecha(p.getFecha()),
                        p -> sistema.pedidos().nombreCliente(p), Pedido::getEstado, p -> Formato.pesos(p.total())),
                p -> false);

        JPanel tablas = new JPanel(new GridLayout(2, 1, 0, 14));
        tablas.setOpaque(false);
        tablas.add(Estilo.tarjeta("Productos en o bajo stock mínimo", Estilo.tabla(new JTable(modeloAlertas))));
        tablas.add(Estilo.tarjeta("Pedidos recientes", Estilo.tabla(new JTable(modeloRecientes))));

        add(indicadores, BorderLayout.NORTH);
        add(tablas, BorderLayout.CENTER);
    }

    /**
     * Crea una tarjeta de indicador (clase CSS {@code .kpi}).
     *
     * @param etiqueta nombre del indicador
     * @param valor    etiqueta donde se escribe el valor
     * @return tarjeta
     */
    private JPanel indicador(String etiqueta, JLabel valor) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 6));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Estilo.BORDE, 1, true),
                BorderFactory.createEmptyBorder(14, 16, 14, 16)));
        tarjeta.setPreferredSize(new Dimension(0, 92));
        valor.setFont(Estilo.fuente(Font.BOLD, 26));
        valor.setForeground(Estilo.VERDE_OSCURO);
        tarjeta.add(Estilo.tenue(etiqueta), BorderLayout.NORTH);
        tarjeta.add(valor, BorderLayout.CENTER);
        return tarjeta;
    }

    /**
     * Recalcula los indicadores y las tablas.
     */
    @Override
    public void refrescar() {
        List<Producto> enAlerta = sistema.inventario().productosBajoMinimo();
        productosActivos.setText(String.valueOf(sistema.productos().activos().size()));
        pedidosPendientes.setText(String.valueOf(sistema.pedidos().pendientes()));
        ventas.setText(Formato.pesos(sistema.pedidos().ventasUltimosDias(30)));
        alertas.setText(String.valueOf(enAlerta.size()));
        if (enAlerta.isEmpty()) {
            alertas.setForeground(Estilo.VERDE_OSCURO);
            tarjetaAlertas.setBackground(Color.WHITE);
        } else {
            alertas.setForeground(Estilo.PELIGRO);
            tarjetaAlertas.setBackground(Estilo.ALERTA_FONDO);
        }
        modeloAlertas.setFilas(enAlerta);
        modeloRecientes.setFilas(sistema.pedidos().recientes(5));
    }
}
