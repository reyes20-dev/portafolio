package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.datos.DatosDemo;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JTextField;

/**
 * Formulario de registro y edición de productos.
 */
public class DialogoProducto extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final int id;
    private final JTextField codigo = new JTextField(14);
    private final JTextField descripcion = new JTextField(30);
    private final JComboBox<String> categoria = new JComboBox<>(DatosDemo.CATEGORIAS.toArray(new String[0]));
    private final JComboBox<String> unidad = new JComboBox<>(DatosDemo.UNIDADES.toArray(new String[0]));
    private final JTextField precio = new JTextField(10);
    private final JTextField minimo = new JTextField(10);
    private final JCheckBox activo = new JCheckBox("Producto activo", true);

    /**
     * Crea el diálogo.
     *
     * @param ventana  ventana principal
     * @param sistema  fachada de servicios
     * @param producto producto a editar, o {@code null} para crear
     */
    public DialogoProducto(VentanaPrincipal ventana, Sistema sistema, Producto producto) {
        super(ventana, titulo(producto));
        this.sistema = sistema;
        if (producto == null) {
            this.id = 0;
        } else {
            this.id = producto.getId();
            codigo.setText(producto.getCodigo());
            descripcion.setText(producto.getDescripcion());
            categoria.setSelectedItem(producto.getCategoria());
            unidad.setSelectedItem(producto.getUnidad());
            precio.setText(String.valueOf(Math.round(producto.getPrecio())));
            minimo.setText(String.valueOf(producto.getStockMinimo()));
            activo.setSelected(producto.isActivo());
        }
        activo.setOpaque(false);
        Formulario form = new Formulario()
                .campo("Código", codigo, false)
                .campo("Categoría", categoria, false)
                .campo("Descripción", descripcion, true)
                .campo("Unidad", unidad, false)
                .campo("Precio (COP)", precio, false)
                .campo("Stock mínimo", minimo, false)
                .campo("Estado", activo, false);
        montar(form, "Guardar");
    }

    /**
     * Devuelve el título del diálogo según si se crea o se edita.
     *
     * @param producto registro a editar, o {@code null}
     * @return título
     */
    private static String titulo(Producto producto) {
        String titulo;
        if (producto == null) {
            titulo = "Nuevo producto";
        } else {
            titulo = "Editar producto";
        }
        return titulo;
    }

    /**
     * Valida y guarda el producto.
     *
     * @return mensaje de confirmación
     */
    @Override
    protected String guardar() {
        sistema.productos().guardar(id, codigo.getText(), descripcion.getText(), (String) categoria.getSelectedItem(),
                (String) unidad.getSelectedItem(), Double.parseDouble(precio.getText().trim()),
                Integer.parseInt(minimo.getText().trim()), activo.isSelected());
        return "Producto guardado";
    }
}
