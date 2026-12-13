package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.datos.DatosDemo;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.Rol;
import co.agroinsumos.agrocontrol.servicio.Formato;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Function;

/**
 * Listado de productos con búsqueda, filtro por categoría y resaltado de los
 * productos en alerta. Solo el administrador crea y edita.
 */
public class PanelProductos extends PanelVista {

    private static final long serialVersionUID = 1L;

    private final JTextField texto = new JTextField(18);
    private final JComboBox<String> categoria = new JComboBox<>();
    private final JButton nuevo = Estilo.boton("+ Nuevo producto", Estilo.TipoBoton.PRIMARIO);
    private final ModeloTabla<Producto> modelo;
    private final JTable tabla;

    /**
     * Crea la vista de productos.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    public PanelProductos(Sistema sistema, VentanaPrincipal ventana) {
        super(sistema, ventana);
        categoria.addItem("Todas");
        DatosDemo.CATEGORIAS.forEach(categoria::addItem);
        categoria.setPreferredSize(new Dimension(170, 34));
        texto.setPreferredSize(new Dimension(220, 34));
        modelo = new ModeloTabla<>(
                List.of("Código", "Descripción", "Categoría", "Unidad", "Precio", "Existencias", "Stock mín.", "Estado"),
                List.<Function<Producto, Object>>of(Producto::getCodigo, Producto::getDescripcion, Producto::getCategoria,
                        Producto::getUnidad, p -> Formato.pesos(p.getPrecio()),
                        p -> sistema.inventario().existencias(p.getId()), Producto::getStockMinimo,
                        p -> estadoTexto(p)),
                p -> sistema.inventario().enAlerta(p));
        tabla = new JTable(modelo);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(260);
        tabla.addMouseListener(new MouseAdapter() {
            /**
             * Abre la edición con doble clic (solo administrador).
             *
             * @param e evento del mouse
             */
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && puede(Rol.ADMINISTRADOR) && tabla.getSelectedRow() >= 0) {
                    editar(modelo.getFila(tabla.convertRowIndexToModel(tabla.getSelectedRow())));
                }
            }
        });
        nuevo.addActionListener(e -> editar(null));
        texto.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) {
                refrescar();
            }

            @Override
            public void removeUpdate(DocumentEvent e) {
                refrescar();
            }

            @Override
            public void changedUpdate(DocumentEvent e) {
                refrescar();
            }
        });
        categoria.addActionListener(e -> refrescar());

        BarraHerramientas barra = new BarraHerramientas()
                .filtro("Buscar", texto)
                .filtro("Categoría", categoria)
                .accion(nuevo);
        add(barra, BorderLayout.NORTH);
        add(Estilo.tarjeta(null, Estilo.tabla(tabla)), BorderLayout.CENTER);
        add(Estilo.tenue("Doble clic sobre un producto para editarlo (administrador). Filas en rojo: en o bajo stock mínimo."),
                BorderLayout.SOUTH);
    }

    /**
     * Devuelve el texto del estado del producto.
     *
     * @param producto producto
     * @return Activo o Inactivo
     */
    private static String estadoTexto(Producto producto) {
        String estado;
        if (producto.isActivo()) {
            estado = "Activo";
        } else {
            estado = "Inactivo";
        }
        return estado;
    }

    /**
     * Abre el diálogo de producto.
     *
     * @param producto producto a editar, o {@code null} para uno nuevo
     */
    private void editar(Producto producto) {
        new DialogoProducto(ventana, sistema, producto).setVisible(true);
    }

    /**
     * Aplica los filtros y recarga la tabla.
     */
    @Override
    public void refrescar() {
        String filtroCategoria = "";
        if (categoria.getSelectedIndex() > 0) {
            filtroCategoria = (String) categoria.getSelectedItem();
        }
        nuevo.setVisible(puede(Rol.ADMINISTRADOR));
        modelo.setFilas(sistema.productos().buscar(texto.getText(), filtroCategoria));
    }
}
