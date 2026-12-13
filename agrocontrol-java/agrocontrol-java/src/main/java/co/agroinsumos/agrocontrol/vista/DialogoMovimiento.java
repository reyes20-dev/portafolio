package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTextField;
import java.awt.Dimension;

/**
 * Formulario para registrar una entrada o una salida de inventario.
 */
public class DialogoMovimiento extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final TipoMovimiento tipo;
    private final JComboBox<Producto> producto;
    private final JComboBox<String> motivo;
    private final JTextField cantidad = new JTextField(8);
    private final JTextField referencia = new JTextField(20);
    private final JLabel existencias = Estilo.tenue(" ");

    /**
     * Crea el diálogo.
     *
     * @param ventana ventana principal
     * @param sistema fachada de servicios
     * @param tipo    entrada o salida
     */
    public DialogoMovimiento(VentanaPrincipal ventana, Sistema sistema, TipoMovimiento tipo) {
        super(ventana, String.format("Registrar %s de inventario", tipo.getEtiqueta().toLowerCase()));
        this.sistema = sistema;
        this.tipo = tipo;
        producto = new JComboBox<>(sistema.productos().activos().toArray(new Producto[0]));
        producto.setPreferredSize(new Dimension(380, 34));
        if (tipo == TipoMovimiento.ENTRADA) {
            motivo = new JComboBox<>(new String[]{"Compra", "Devolución de cliente", "Ajuste"});
        } else {
            motivo = new JComboBox<>(new String[]{"Ajuste", "Avería", "Vencimiento", "Devolución a proveedor"});
        }
        producto.addActionListener(e -> mostrarExistencias());
        mostrarExistencias();
        Formulario form = new Formulario()
                .campo("Producto", producto, true)
                .fila(existencias)
                .campo("Motivo", motivo, false)
                .campo("Cantidad", cantidad, false)
                .campo("Referencia (factura, nota)", referencia, true);
        montar(form, "Registrar");
    }

    /**
     * Muestra las existencias del producto seleccionado.
     */
    private void mostrarExistencias() {
        Producto seleccionado = (Producto) producto.getSelectedItem();
        if (seleccionado != null) {
            existencias.setText(String.format("Existencias actuales: %d %s(s)",
                    sistema.inventario().existencias(seleccionado.getId()), seleccionado.getUnidad().toLowerCase()));
        }
    }

    /**
     * Registra el movimiento.
     *
     * @return mensaje de confirmación o de alerta
     */
    @Override
    protected String guardar() {
        Producto seleccionado = (Producto) producto.getSelectedItem();
        boolean alerta = sistema.inventario().registrarMovimiento(seleccionado.getId(), tipo,
                (String) motivo.getSelectedItem(), Integer.parseInt(cantidad.getText().trim()),
                referencia.getText().trim(), sistema.getSesion().getUsuario());
        String mensaje;
        if (alerta) {
            mensaje = String.format("Atención: %s quedó en stock mínimo", seleccionado.getDescripcion());
        } else {
            mensaje = "Movimiento registrado";
        }
        return mensaje;
    }
}
