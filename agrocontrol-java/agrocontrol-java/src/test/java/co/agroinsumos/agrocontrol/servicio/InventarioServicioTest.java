package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.MemoriaPersistencia;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;
import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertThrows;
import static org.junit.Assert.assertTrue;

/**
 * Pruebas de las reglas de existencias, reservas y alertas.
 */
public class InventarioServicioTest {

    private Sistema sistema;
    private MemoriaPersistencia persistencia;

    /**
     * Crea un sistema con los datos de demostración antes de cada prueba.
     */
    @Before
    public void preparar() {
        persistencia = new MemoriaPersistencia();
        sistema = new Sistema(persistencia);
    }

    /**
     * Las existencias resultan de entradas menos salidas: Urea entra 60 y
     * sale 12 en PED-0001.
     */
    @Test
    public void existenciasSeCalculanDesdeMovimientos() {
        assertEquals(48, sistema.inventario().existencias(1));
    }

    /**
     * Lo reservado en pedidos pendientes reduce lo disponible: PED-0005
     * reserva 8 bultos de Urea.
     */
    @Test
    public void disponibleDescuentaReservado() {
        assertEquals(8, sistema.inventario().reservado(1, 0));
        assertEquals(40, sistema.inventario().disponible(1));
    }

    /**
     * FER-003 (8 bultos, mínimo 10) y VET-001 (8 frascos, mínimo 10) están en alerta.
     */
    @Test
    public void detectaProductosBajoMinimo() {
        assertEquals(2, sistema.inventario().productosBajoMinimo().size());
    }

    /**
     * No se permite sacar más de lo que hay en bodega.
     */
    @Test
    public void salidaMayorQueExistenciasSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> sistema.inventario()
                .registrarMovimiento(3, TipoMovimiento.SALIDA, "Ajuste", 500, "", "admin"));
    }

    /**
     * Una entrada aumenta las existencias y se guarda.
     */
    @Test
    public void entradaAumentaExistenciasYGuarda() {
        int antes = persistencia.getGuardados();
        boolean alerta = sistema.inventario().registrarMovimiento(3, TipoMovimiento.ENTRADA, "Compra", 30, "FAC-1", "admin");
        assertEquals(38, sistema.inventario().existencias(3));
        assertFalse(alerta);
        assertTrue(persistencia.getGuardados() > antes);
    }

    /**
     * Una salida que deja el producto en el mínimo devuelve alerta.
     */
    @Test
    public void salidaQueLlegaAlMinimoGeneraAlerta() {
        boolean alerta = sistema.inventario().registrarMovimiento(1, TipoMovimiento.SALIDA, "Avería", 28, "", "admin");
        assertTrue(alerta);
    }

    /**
     * La cantidad debe ser positiva.
     */
    @Test
    public void cantidadCeroSeRechaza() {
        assertThrows(ReglaNegocioException.class, () -> sistema.inventario()
                .registrarMovimiento(1, TipoMovimiento.ENTRADA, "Compra", 0, "", "admin"));
    }
}
