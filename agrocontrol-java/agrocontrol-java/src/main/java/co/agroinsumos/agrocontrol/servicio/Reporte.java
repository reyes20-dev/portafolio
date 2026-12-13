package co.agroinsumos.agrocontrol.servicio;

import java.util.List;

/**
 * Datos tabulares de un reporte, listos para mostrar o exportar.
 *
 * @param titulo   título del reporte
 * @param columnas encabezados
 * @param filas    valores de cada fila
 */
public record Reporte(String titulo, List<String> columnas, List<List<String>> filas) {
}
