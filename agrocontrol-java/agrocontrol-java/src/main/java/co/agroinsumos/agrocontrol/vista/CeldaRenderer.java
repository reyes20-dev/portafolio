package co.agroinsumos.agrocontrol.vista;

import co.agroinsumos.agrocontrol.modelo.EstadoPedido;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;

/**
 * Dibuja las celdas de las tablas: números alineados a la derecha, estados de
 * pedido con su color y filas en alerta resaltadas en rojo (clases CSS
 * {@code .num}, {@code .badge} y {@code .row-alert} del prototipo).
 */
public class CeldaRenderer extends DefaultTableCellRenderer {

    private static final long serialVersionUID = 1L;

    /**
     * Configura la celda según su contenido y la fila.
     *
     * @param tabla        tabla
     * @param valor        valor de la celda
     * @param seleccionada si la fila está seleccionada
     * @param foco         si la celda tiene el foco
     * @param fila         índice de fila
     * @param columna      índice de columna
     * @return componente que dibuja la celda
     */
    @Override
    public Component getTableCellRendererComponent(JTable tabla, Object valor, boolean seleccionada, boolean foco,
                                                   int fila, int columna) {
        JLabel celda = (JLabel) super.getTableCellRendererComponent(tabla, valor, seleccionada, false, fila, columna);
        celda.setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
        celda.setFont(Estilo.fuente(Font.PLAIN, 13));
        celda.setForeground(Estilo.TEXTO);
        celda.setHorizontalAlignment(SwingConstants.LEFT);
        boolean alerta = false;
        if (tabla.getModel() instanceof ModeloTabla) {
            alerta = ((ModeloTabla) tabla.getModel()).esFilaAlerta(tabla.convertRowIndexToModel(fila));
        }
        if (seleccionada) {
            celda.setBackground(Estilo.VERDE_SUAVE);
        } else if (alerta) {
            celda.setBackground(Estilo.ALERTA_FONDO);
        } else {
            celda.setBackground(Color.WHITE);
        }
        if (valor instanceof Number || esMoneda(valor)) {
            celda.setHorizontalAlignment(SwingConstants.RIGHT);
        }
        if (valor instanceof EstadoPedido) {
            celda.setFont(Estilo.fuente(Font.BOLD, 13));
            celda.setForeground(colorEstado((EstadoPedido) valor));
        } else if (alerta && valor instanceof Number) {
            celda.setFont(Estilo.fuente(Font.BOLD, 13));
            celda.setForeground(Estilo.PELIGRO);
        }
        return celda;
    }

    /**
     * Indica si el valor es un texto numérico o con formato de pesos.
     *
     * @param valor valor de la celda
     * @return {@code true} si debe alinearse a la derecha
     */
    private boolean esMoneda(Object valor) {
        boolean moneda = false;
        if (valor instanceof String) {
            String texto = (String) valor;
            moneda = texto.startsWith("$") || texto.matches("-?[0-9]+([.,][0-9]+)?") || "—".equals(texto);
        }
        return moneda;
    }

    /**
     * Devuelve el color asociado a cada estado del pedido.
     *
     * @param estado estado
     * @return color del texto
     */
    public static Color colorEstado(EstadoPedido estado) {
        Color color;
        switch (estado) {
            case REGISTRADO:
                color = Estilo.AZUL;
                break;
            case EN_PREPARACION:
                color = Estilo.NARANJA;
                break;
            case DESPACHADO:
                color = Estilo.MORADO;
                break;
            case ENTREGADO:
                color = Estilo.VERDE;
                break;
            default:
                color = Estilo.PELIGRO;
                break;
        }
        return color;
    }
}
