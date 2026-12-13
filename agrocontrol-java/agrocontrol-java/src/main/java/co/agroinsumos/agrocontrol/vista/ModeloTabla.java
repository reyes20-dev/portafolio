package co.agroinsumos.agrocontrol.vista;

import javax.swing.table.AbstractTableModel;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Modelo de tabla genérico: recibe una lista de objetos y una función por
 * columna que extrae el valor a mostrar. Evita escribir un modelo distinto
 * para cada entidad.
 *
 * @param <T> tipo de objeto de cada fila
 */
public class ModeloTabla<T> extends AbstractTableModel {

    private static final long serialVersionUID = 1L;

    private final List<String> columnas;
    private final List<Function<T, Object>> extractores;
    private final Predicate<T> alerta;
    private List<T> filas = new ArrayList<>();

    /**
     * Crea el modelo.
     *
     * @param columnas    encabezados
     * @param extractores funciones que obtienen el valor de cada columna
     * @param alerta      condición para resaltar la fila en rojo
     */
    public ModeloTabla(List<String> columnas, List<Function<T, Object>> extractores, Predicate<T> alerta) {
        this.columnas = columnas;
        this.extractores = extractores;
        this.alerta = alerta;
    }

    /**
     * Reemplaza los datos de la tabla.
     *
     * @param nuevasFilas objetos a mostrar
     */
    public void setFilas(List<T> nuevasFilas) {
        this.filas = new ArrayList<>(nuevasFilas);
        fireTableDataChanged();
    }

    /**
     * Devuelve el objeto de una fila.
     *
     * @param fila índice en el modelo
     * @return objeto de la fila
     */
    public T getFila(int fila) {
        return filas.get(fila);
    }

    /**
     * Indica si la fila debe resaltarse como alerta.
     *
     * @param fila índice en el modelo
     * @return {@code true} si cumple la condición de alerta
     */
    public boolean esFilaAlerta(int fila) {
        return fila < filas.size() && alerta.test(filas.get(fila));
    }

    @Override
    public int getRowCount() {
        return filas.size();
    }

    @Override
    public int getColumnCount() {
        return columnas.size();
    }

    @Override
    public String getColumnName(int columna) {
        return columnas.get(columna);
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        return extractores.get(columna).apply(filas.get(fila));
    }
}
