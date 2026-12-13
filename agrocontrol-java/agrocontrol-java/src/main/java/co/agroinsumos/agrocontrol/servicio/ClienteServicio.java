package co.agroinsumos.agrocontrol.servicio;

import co.agroinsumos.agrocontrol.datos.BaseDatos;
import co.agroinsumos.agrocontrol.datos.Persistencia;
import co.agroinsumos.agrocontrol.modelo.Cliente;

import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * Registro y consulta de clientes (productores).
 */
public class ClienteServicio {

    private static final String PATRON_DOCUMENTO = "[0-9]{5,12}";
    private static final String PATRON_TELEFONO = "[0-9]{7,10}";

    private final BaseDatos bd;
    private final Persistencia persistencia;

    /**
     * Crea el servicio.
     *
     * @param bd           base de datos
     * @param persistencia almacenamiento
     */
    public ClienteServicio(BaseDatos bd, Persistencia persistencia) {
        this.bd = bd;
        this.persistencia = persistencia;
    }

    /**
     * Lista los clientes cuyo nombre o documento contiene el texto.
     *
     * @param texto texto a buscar (vacío para todos)
     * @return clientes filtrados
     */
    public List<Cliente> buscar(String texto) {
        String buscado = texto.trim().toLowerCase(Locale.ROOT);
        return bd.getClientes().stream()
                .filter(c -> c.getNombre().toLowerCase(Locale.ROOT).contains(buscado) || c.getDocumento().contains(buscado))
                .collect(Collectors.toList());
    }

    /**
     * Cuenta los pedidos de un cliente.
     *
     * @param clienteId cliente
     * @return número de pedidos
     */
    public long numeroPedidos(int clienteId) {
        return bd.getPedidos().stream().filter(p -> p.getClienteId() == clienteId).count();
    }

    /**
     * Crea o actualiza un cliente.
     *
     * @param id            id a editar, o 0 para crear
     * @param documento     cédula o NIT (5 a 12 dígitos)
     * @param nombre        nombre o finca
     * @param telefono      teléfono (7 a 10 dígitos)
     * @param vereda        vereda o sector
     * @param municipio     municipio
     * @param autorizaDatos autorización de tratamiento de datos
     * @return cliente guardado
     * @throws ReglaNegocioException si falta la autorización, hay datos inválidos o el documento está repetido
     */
    public Cliente guardar(int id, String documento, String nombre, String telefono, String vereda,
                           String municipio, boolean autorizaDatos) {
        if (!autorizaDatos) {
            throw new ReglaNegocioException("Debe registrar la autorización de tratamiento de datos (Ley 1581 de 2012)");
        }
        String doc = documento.trim();
        String tel = telefono.trim();
        if (!doc.matches(PATRON_DOCUMENTO) || !tel.matches(PATRON_TELEFONO)) {
            throw new ReglaNegocioException("El documento debe tener de 5 a 12 dígitos y el teléfono de 7 a 10");
        }
        if (nombre.isBlank() || vereda.isBlank() || municipio.isBlank()) {
            throw new ReglaNegocioException("Nombre, vereda y municipio son obligatorios");
        }
        boolean repetido = bd.getClientes().stream().anyMatch(c -> c.getDocumento().equals(doc) && c.getId() != id);
        if (repetido) {
            throw new ReglaNegocioException("Ya existe un cliente con ese documento");
        }
        Cliente cliente;
        if (id > 0) {
            cliente = bd.cliente(id).orElseThrow(() -> new ReglaNegocioException("El cliente no existe"));
            cliente.actualizar(doc, nombre.trim(), tel, vereda.trim(), municipio.trim());
        } else {
            cliente = new Cliente(BaseDatos.siguienteId(bd.getClientes()), doc, nombre.trim(), tel, vereda.trim(),
                    municipio.trim(), true);
            bd.getClientes().add(cliente);
        }
        persistencia.guardar(bd);
        return cliente;
    }
}
