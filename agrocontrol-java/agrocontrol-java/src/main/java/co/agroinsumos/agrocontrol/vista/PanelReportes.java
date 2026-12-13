package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.servicio.Reporte;
import co.agroinsumos.agrocontrol.servicio.Sistema;
import co.agroinsumos.agrocontrol.servicio.TipoReporte;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.print.PrinterException;
import java.io.File;
import java.io.IOException;
import java.text.MessageFormat;
import java.util.List;

/**
 * Generación de los cuatro reportes con exportación a CSV (Excel) e impresión
 * a PDF.
 */
public class PanelReportes extends PanelVista {

    private static final long serialVersionUID = 1L;

    private final JComboBox<TipoReporte> tipo = new JComboBox<>(TipoReporte.values());
    private final DefaultTableModel modelo = new DefaultTableModel() {
        private static final long serialVersionUID = 1L;

        @Override
        public boolean isCellEditable(int fila, int columna) {
            return false;
        }
    };
    private final JTable tabla = new JTable(modelo);
    private transient Reporte actual;

    /**
     * Crea la vista de reportes.
     *
     * @param sistema fachada de servicios
     * @param ventana ventana principal
     */
    public PanelReportes(Sistema sistema, VentanaPrincipal ventana) {
        super(sistema, ventana);
        tipo.setPreferredSize(new Dimension(260, 34));
        tipo.addActionListener(e -> refrescar());
        JButton csv = Estilo.boton("Exportar Excel (CSV)", Estilo.TipoBoton.NORMAL);
        JButton pdf = Estilo.boton("Imprimir / PDF", Estilo.TipoBoton.PRIMARIO);
        csv.addActionListener(e -> exportarCsv());
        pdf.addActionListener(e -> imprimir());
        add(new BarraHerramientas().filtro("Reporte", tipo).accion(csv).accion(pdf), BorderLayout.NORTH);
        add(Estilo.tarjeta(null, Estilo.tabla(tabla)), BorderLayout.CENTER);
    }

    /**
     * Selecciona un reporte (usado por el generador de pantallazos).
     *
     * @param reporte tipo de reporte
     */
    public void seleccionar(TipoReporte reporte) {
        tipo.setSelectedItem(reporte);
    }

    /**
     * Guarda el reporte actual como CSV.
     */
    private void exportarCsv() {
        JFileChooser selector = new JFileChooser();
        selector.setSelectedFile(new File(String.format("%s.csv", actual.titulo().replace(' ', '_'))));
        if (selector.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            try {
                sistema.reportes().exportarCsv(actual, selector.getSelectedFile().toPath());
                ventana.notificar("Reporte exportado", false);
            } catch (IOException e) {
                ventana.notificar("No se pudo guardar el archivo", true);
            }
        }
    }

    /**
     * Envía la tabla a la impresora del sistema, desde donde se puede guardar
     * como PDF.
     */
    private void imprimir() {
        try {
            tabla.print(JTable.PrintMode.FIT_WIDTH, new MessageFormat(actual.titulo()),
                    new MessageFormat("AgroControl — página {0}"));
        } catch (PrinterException e) {
            ventana.notificar("No se pudo imprimir el reporte", true);
        }
    }

    /**
     * Genera el reporte seleccionado y lo muestra.
     */
    @Override
    public void refrescar() {
        actual = sistema.reportes().generar((TipoReporte) tipo.getSelectedItem());
        modelo.setDataVector(actual.filas().stream().map(List::toArray).toArray(Object[][]::new),
                actual.columnas().toArray());
        tabla.getColumnModel().getColumn(1).setPreferredWidth(260);
    }
}
