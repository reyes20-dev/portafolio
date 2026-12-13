package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.Cliente;
import co.agroinsumos.agrocontrol.servicio.Sistema;

import javax.swing.JCheckBox;
import javax.swing.JTextField;

/**
 * Formulario de registro y edición de clientes, con la autorización de
 * tratamiento de datos exigida por la Ley 1581 de 2012.
 */
public class DialogoCliente extends DialogoBase {

    private static final long serialVersionUID = 1L;

    private final transient Sistema sistema;
    private final int id;
    private final JTextField documento = new JTextField(14);
    private final JTextField telefono = new JTextField(14);
    private final JTextField nombre = new JTextField(30);
    private final JTextField vereda = new JTextField(14);
    private final JTextField municipio = new JTextField("Cabuyaro", 14);
    private final JCheckBox autoriza = new JCheckBox(
            "El cliente autoriza el tratamiento de sus datos personales (Ley 1581 de 2012).");

    /**
     * Crea el diálogo.
     *
     * @param ventana ventana principal
     * @param sistema fachada de servicios
     * @param cliente cliente a editar, o {@code null} para crear
     */
    public DialogoCliente(VentanaPrincipal ventana, Sistema sistema, Cliente cliente) {
        super(ventana, titulo(cliente));
        this.sistema = sistema;
        if (cliente == null) {
            this.id = 0;
        } else {
            this.id = cliente.getId();
            documento.setText(cliente.getDocumento());
            telefono.setText(cliente.getTelefono());
            nombre.setText(cliente.getNombre());
            vereda.setText(cliente.getVereda());
            municipio.setText(cliente.getMunicipio());
            autoriza.setSelected(cliente.isAutorizaDatos());
        }
        autoriza.setOpaque(false);
        Formulario form = new Formulario()
                .campo("Documento / NIT", documento, false)
                .campo("Teléfono", telefono, false)
                .campo("Nombre o finca", nombre, true)
                .campo("Vereda / sector", vereda, false)
                .campo("Municipio", municipio, false)
                .fila(autoriza);
        montar(form, "Guardar");
    }

    /**
     * Llena el formulario con datos de ejemplo (usado por el generador de
     * pantallazos).
     *
     * @param doc       documento
     * @param tel       teléfono
     * @param nom       nombre
     * @param ver       vereda
     * @param autorizar si marca la autorización
     */
    public void llenar(String doc, String tel, String nom, String ver, boolean autorizar) {
        documento.setText(doc);
        telefono.setText(tel);
        nombre.setText(nom);
        vereda.setText(ver);
        autoriza.setSelected(autorizar);
    }

    /**
     * Devuelve el título del diálogo según si se crea o se edita.
     *
     * @param cliente registro a editar, o {@code null}
     * @return título
     */
    private static String titulo(Cliente cliente) {
        String titulo;
        if (cliente == null) {
            titulo = "Nuevo cliente";
        } else {
            titulo = "Editar cliente";
        }
        return titulo;
    }

    /**
     * Valida y guarda el cliente.
     *
     * @return mensaje de confirmación
     */
    @Override
    protected String guardar() {
        sistema.clientes().guardar(id, documento.getText(), nombre.getText(), telefono.getText(), vereda.getText(),
                municipio.getText(), autoriza.isSelected());
        return "Cliente guardado";
    }
}
