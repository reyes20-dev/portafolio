package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Movimiento;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;
import co.agroinsumos.agrocontrol.servicio.Formato;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.JTable;
import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.util.List;
import java.util.function.Function;

/**
 * Existencias, cantidades reservadas y disponibles por producto, más el
 * registro de entradas y salidas.
 */
public class PanelInventario extends PanelVista {

    private static final long serialVersionUID = 1L;

    private final ModeloTabla<Producto> modeloExistencias;
    private final ModeloTabla<Movimiento> modeloMovimientos;

    /**
     * Crea la vista de inventario.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    public PanelInventario(Sistema sistema, VentanaPrincipal ventana) {
        super(sistema, ventana);
        modeloExistencias = new ModeloTabla<>(
                List.of("Código", "Producto", "Unidad", "Existencias", "Reservado", "Disponible", "Stock mín."),
                List.<Function<Producto, Object>>of(Producto::getCodigo, Producto::getDescripcion, Producto::getUnidad,
                        p -> sistema.inventario().existencias(p.getId()),
                        p -> sistema.inventario().reservado(p.getId(), 0),
                        p -> sistema.inventario().disponible(p.getId()), Producto::getStockMinimo),
                p -> sistema.inventario().enAlerta(p));
        modeloMovimientos = new ModeloTabla<>(
                List.of("Fecha", "Producto", "Tipo", "Motivo", "Cantidad", "Referencia", "Usuario"),
                List.<Function<Movimiento, Object>>of(m -> Formato.fecha(m.getFecha()),
                        m -> sistema.getBaseDatos().producto(m.getProductoId()).map(Producto::getCodigo).orElse(""),
                        Movimiento::getTipo, Movimiento::getMotivo, Movimiento::getCantidad, Movimiento::getReferencia,
                        Movimiento::getUsuario),
                m -> false);
        JTable existencias = new JTable(modeloExistencias);
        existencias.getColumnModel().getColumn(1).setPreferredWidth(260);

        JButton entrada = Estilo.boton("+ Registrar entrada", Estilo.TipoBoton.PRIMARIO);
        JButton salida = Estilo.boton("- Registrar salida", Estilo.TipoBoton.NORMAL);
        entrada.addActionListener(e -> new DialogoMovimiento(ventana, sistema, TipoMovimiento.ENTRADA).setVisible(true));
        salida.addActionListener(e -> new DialogoMovimiento(ventana, sistema, TipoMovimiento.SALIDA).setVisible(true));
        BarraHerramientas barra = new BarraHerramientas()
                .filtro("", Estilo.tenue("Disponible = existencias - reservado en pedidos no despachados"))
                .accion(salida)
                .accion(entrada);

        JPanel tablas = new JPanel(new GridLayout(2, 1, 0, 14));
        tablas.setOpaque(false);
        tablas.add(Estilo.tarjeta("Existencias actuales", Estilo.tabla(existencias)));
        tablas.add(Estilo.tarjeta("Últimos movimientos", Estilo.tabla(new JTable(modeloMovimientos))));
        add(barra, BorderLayout.NORTH);
        add(tablas, BorderLayout.CENTER);
    }

    /**
     * Recarga existencias y movimientos.
     */
    @Override
    public void refrescar() {
        modeloExistencias.setFilas(sistema.productos().activos());
        modeloMovimientos.setFilas(sistema.inventario().ultimosMovimientos(12));
    }
}
