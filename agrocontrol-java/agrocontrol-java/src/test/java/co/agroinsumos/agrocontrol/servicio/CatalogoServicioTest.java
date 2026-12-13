package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.MemoriaPersistencia;
import co.agroinsumos.agrocontrol.modelo.Producto;
import org.junit.Before;
import org.junit.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de productos, clientes, autenticación y reportes.
 */
public class CatalogoServicioTest {

    private Sistema sistema;

    /**
     * Prepara el sistema.
     */
    @Before
    public void preparar() {
        sistema = new Sistema(new MemoriaPersistencia());
    }

    /**
     * Solo las credenciales correctas inician sesión.
     */
    @Test
    public void autenticacion() {
        assertTrue(sistema.iniciarSesion("admin", "admin123"));
        assertFalse(sistema.iniciarSesion("admin", "otra"));
    }

    /**
     * Un código de producto no se puede repetir.
     */
    @Test
    public void codigoDeProductoUnico() {
        assertThrows(ReglaNegocioException.class, () -> sistema.productos()
                .guardar(0, "fer-001", "Duplicado", "Fertilizantes", "Bulto", 1000, 1, true));
    }

    /**
     * Un producto nuevo recibe id consecutivo y código en mayúsculas.
     */
    @Test
    public void creaProducto() {
        Producto p = sistema.productos().guardar(0, "her-003", "Pala", "Herramientas", "Unidad", 45000, 5, true);
        assertEquals(11, p.getId());
        assertEquals("HER-003", p.getCodigo());
    }

    /**
     * Un producto inactivo no aparece entre los que se pueden pedir.
     */
    @Test
    public void inactivarProducto() {
        sistema.productos().guardar(9, "HER-001", "Machete 22\" Gavilán", "Herramientas", "Unidad", 32000, 8, false);
        assertEquals(9, sistema.productos().activos().size());
    }

    /**
     * El cliente exige autorización de datos y documento único.
     */
    @Test
    public void reglasDeCliente() {
        assertThrows(ReglaNegocioException.class, () -> sistema.clientes()
                .guardar(0, "12345678", "Finca Nueva", "3101234567", "Vereda X", "Cabuyaro", false));
        assertThrows(ReglaNegocioException.class, () -> sistema.clientes()
                .guardar(0, "17345210", "Finca Nueva", "3101234567", "Vereda X", "Cabuyaro", true));
        assertEquals(6, sistema.clientes()
                .guardar(0, "12345678", "Finca Nueva", "3101234567", "Vereda X", "Cabuyaro", true).getId());
    }

    /**
     * Los cuatro reportes se generan y el CSV se escribe.
     *
     * @throws Exception si falla la escritura temporal
     */
    @Test
    public void reportesYExportacion() throws Exception {
        for (TipoReporte tipo : TipoReporte.values()) {
            assertFalse(sistema.reportes().generar(tipo).filas().isEmpty());
        }
        assertEquals(2, sistema.reportes().generar(TipoReporte.BAJO_MINIMO).filas().size());
        Path archivo = Files.createTempFile("reporte", ".csv");
        sistema.reportes().exportarCsv(sistema.reportes().generar(TipoReporte.EXISTENCIAS), archivo);
        assertTrue(Files.readString(archivo).contains("FER-001"));
        Files.delete(archivo);
    }

    /**
     * Solo el administrador restablece los datos.
     */
    @Test
    public void restablecerSoloAdministrador() {
        sistema.iniciarSesion("vendedor", "vend123");
        assertThrows(ReglaNegocioException.class, () -> sistema.restablecerDatos());
        sistema.iniciarSesion("admin", "admin123");
        sistema.restablecerDatos();
        assertEquals(5, sistema.getBaseDatos().getPedidos().size());
    }
}
