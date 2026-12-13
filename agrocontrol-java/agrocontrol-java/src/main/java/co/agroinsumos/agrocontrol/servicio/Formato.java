package co.agroinsumos.agrocontrol.servicio;

import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Utilidades de formato de valores en pesos colombianos y fechas.
 */
public final class Formato {

    private static final Locale COLOMBIA = Locale.forLanguageTag("es-CO");
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    /**
     * Constructor privado: clase de utilidad.
     */
    private Formato() {
    }

    /**
     * Formatea un valor como pesos colombianos sin decimales.
     *
     * @param valor valor
     * @return texto como $1.234.567
     */
    public static String pesos(double valor) {
        NumberFormat numero = NumberFormat.getIntegerInstance(COLOMBIA);
        return String.format("$%s", numero.format(Math.round(valor)));
    }

    /**
     * Formatea una fecha como dd/mm/aaaa.
     *
     * @param fecha fecha
     * @return texto de la fecha
     */
    public static String fecha(LocalDateTime fecha) {
        return FECHA.format(fecha);
    }

    /**
     * Formatea una fecha con hora como dd/mm/aaaa hh:mm.
     *
     * @param fecha fecha
     * @return texto de la fecha y hora
     */
    public static String fechaHora(LocalDateTime fecha) {
        return FECHA_HORA.format(fecha);
    }
}
