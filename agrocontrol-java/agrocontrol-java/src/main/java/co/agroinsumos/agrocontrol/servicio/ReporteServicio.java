package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.BaseDatos;
import co.agroinsumos.agrocontrol.modelo.Movimiento;
import co.agroinsumos.agrocontrol.modelo.Pedido;
import co.agroinsumos.agrocontrol.modelo.Producto;
import co.agroinsumos.agrocontrol.modelo.TipoMovimiento;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Generación y exportación de los cuatro reportes del sistema.
 */
public class ReporteServicio {

    private final BaseDatos bd;
    private final InventarioServicio inventario;

    /**
     * Crea el servicio.
     *
     * @param bd         base de datos
     * @param inventario servicio de inventario
     */
    public ReporteServicio(BaseDatos bd, InventarioServicio inventario) {
        this.bd = bd;
        this.inventario = inventario;
    }

    /**
     * Genera el reporte solicitado.
     *
     * @param tipo tipo de reporte
     * @return reporte con columnas y filas
     */
    public Reporte generar(TipoReporte tipo) {
        Reporte reporte;
        switch (tipo) {
            case EXISTENCIAS:
                reporte = existencias();
                break;
            case BAJO_MINIMO:
                reporte = bajoMinimo();
                break;
            case VENTAS:
                reporte = ventas();
                break;
            default:
                reporte = rotacion();
                break;
        }
        return reporte;
    }

    /**
     * Reporte de existencias y valor del inventario.
     *
     * @return reporte
     */
    private Reporte existencias() {
        List<List<String>> filas = new ArrayList<>();
        double valorTotal = 0;
        for (Producto p : activos()) {
            int stock = inventario.existencias(p.getId());
            double valor = stock * p.getPrecio();
            valorTotal += valor;
            filas.add(List.of(p.getCodigo(), p.getDescripcion(), p.getCategoria(), String.valueOf(stock), Formato.pesos(valor)));
        }
        filas.add(List.of("", "", "", "TOTAL", Formato.pesos(valorTotal)));
        return new Reporte(TipoReporte.EXISTENCIAS.getTitulo(),
                List.of("Código", "Producto", "Categoría", "Existencias", "Valor inventario"), filas);
    }

    /**
     * Reporte de productos bajo stock mínimo con la cantidad sugerida para
     * comprar (llevar el producto al doble de su mínimo).
     *
     * @return reporte
     */
    private Reporte bajoMinimo() {
        List<List<String>> filas = new ArrayList<>();
        for (Producto p : inventario.productosBajoMinimo()) {
            int stock = inventario.existencias(p.getId());
            int sugerido = p.getStockMinimo() * 2 - stock;
            filas.add(List.of(p.getCodigo(), p.getDescripcion(), String.valueOf(stock),
                    String.valueOf(p.getStockMinimo()), String.valueOf(sugerido)));
        }
        return new Reporte(TipoReporte.BAJO_MINIMO.getTitulo(),
                List.of("Código", "Producto", "Existencias", "Stock mínimo", "Compra sugerida"), filas);
    }

    /**
     * Reporte de ventas: pedidos despachados o entregados.
     *
     * @return reporte
     */
    private Reporte ventas() {
        List<List<String>> filas = new ArrayList<>();
        double total = 0;
        List<Pedido> vendidos = bd.getPedidos().stream()
                .filter(p -> p.getEstado().esVenta())
                .sorted(Comparator.comparing(Pedido::getFecha))
                .collect(Collectors.toList());
        for (Pedido p : vendidos) {
            String cliente = bd.cliente(p.getClienteId()).map(c -> c.getNombre()).orElse("");
            filas.add(List.of(p.getCodigo(), Formato.fecha(p.getFecha()), cliente, p.getEstado().getEtiqueta(),
                    Formato.pesos(p.total())));
            total += p.total();
        }
        filas.add(List.of("", "", "", "TOTAL", Formato.pesos(total)));
        return new Reporte(TipoReporte.VENTAS.getTitulo(),
                List.of("Pedido", "Fecha", "Cliente", "Estado", "Total"), filas);
    }

    /**
     * Reporte de rotación: unidades vendidas frente a existencias.
     *
     * @return reporte
     */
    private Reporte rotacion() {
        List<Producto> productos = new ArrayList<>(activos());
        productos.sort(Comparator.comparingInt(this::unidadesVendidas).reversed());
        List<List<String>> filas = new ArrayList<>();
        for (Producto p : productos) {
            int vendidas = unidadesVendidas(p);
            int stock = inventario.existencias(p.getId());
            String indice;
            if (stock > 0) {
                indice = String.format(Locale.ROOT, "%.2f", (double) vendidas / stock);
            } else {
                indice = "—";
            }
            filas.add(List.of(p.getCodigo(), p.getDescripcion(), String.valueOf(vendidas), String.valueOf(stock), indice));
        }
        return new Reporte(TipoReporte.ROTACION.getTitulo(),
                List.of("Código", "Producto", "Unidades vendidas", "Existencias", "Índice de rotación"), filas);
    }

    /**
     * Suma las salidas por venta de un producto.
     *
     * @param producto producto
     * @return unidades vendidas
     */
    private int unidadesVendidas(Producto producto) {
        int total = 0;
        for (Movimiento m : bd.getMovimientos()) {
            if (m.getProductoId() == producto.getId() && m.getTipo() == TipoMovimiento.SALIDA
                    && "Venta".equals(m.getMotivo())) {
                total += m.getCantidad();
            }
        }
        return total;
    }

    /**
     * Devuelve los productos activos.
     *
     * @return productos activos
     */
    private List<Producto> activos() {
        return bd.getProductos().stream().filter(Producto::isActivo).collect(Collectors.toList());
    }

    /**
     * Exporta el reporte a un archivo CSV separado por punto y coma, que Excel
     * abre directamente.
     *
     * @param reporte reporte a exportar
     * @param destino archivo destino
     * @throws IOException si no se puede escribir el archivo
     */
    public void exportarCsv(Reporte reporte, Path destino) throws IOException {
        StringBuilder csv = new StringBuilder("﻿");
        csv.append(String.join(";", reporte.columnas())).append(System.lineSeparator());
        for (List<String> fila : reporte.filas()) {
            List<String> celdas = fila.stream().map(c -> String.format("\"%s\"", c.replace("\"", "\"\"")))
                    .collect(Collectors.toList());
            csv.append(String.join(";", celdas)).append(System.lineSeparator());
        }
        Files.writeString(destino, csv.toString(), StandardCharsets.UTF_8);
    }
}
