package co.agroinsumos.agrocontrol.modelo;

/**
 * Productor o empresa que compra a la distribuidora.
 */
public class Cliente extends Entidad {

    private static final long serialVersionUID = 1L;

    private String documento;
    private String nombre;
    private String telefono;
    private String vereda;
    private String municipio;
    private boolean autorizaDatos;

    /**
     * Crea un cliente.
     *
     * @param id            identificador
     * @param documento     cédula o NIT
     * @param nombre        nombre o finca
     * @param telefono      teléfono de contacto
     * @param vereda        vereda o sector
     * @param municipio     municipio
     * @param autorizaDatos autorización de tratamiento de datos (Ley 1581 de 2012)
     */
    public Cliente(int id, String documento, String nombre, String telefono, String vereda,
                   String municipio, boolean autorizaDatos) {
        super(id);
        this.documento = documento;
        this.nombre = nombre;
        this.telefono = telefono;
        this.vereda = vereda;
        this.municipio = municipio;
        this.autorizaDatos = autorizaDatos;
    }

    /**
     * Actualiza los datos del cliente.
     *
     * @param nuevoDocumento documento
     * @param nuevoNombre    nombre
     * @param nuevoTelefono  teléfono
     * @param nuevaVereda    vereda
     * @param nuevoMunicipio municipio
     */
    public void actualizar(String nuevoDocumento, String nuevoNombre, String nuevoTelefono,
                           String nuevaVereda, String nuevoMunicipio) {
        this.documento = nuevoDocumento;
        this.nombre = nuevoNombre;
        this.telefono = nuevoTelefono;
        this.vereda = nuevaVereda;
        this.municipio = nuevoMunicipio;
    }

    /**
     * Devuelve el documento.
     *
     * @return cédula o NIT
     */
    public String getDocumento() {
        return documento;
    }

    /**
     * Devuelve el nombre.
     *
     * @return nombre o finca
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Devuelve el teléfono.
     *
     * @return teléfono
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Devuelve la vereda.
     *
     * @return vereda o sector
     */
    public String getVereda() {
        return vereda;
    }

    /**
     * Devuelve el municipio.
     *
     * @return municipio
     */
    public String getMunicipio() {
        return municipio;
    }

    /**
     * Indica si el cliente autorizó el tratamiento de datos.
     *
     * @return {@code true} si autorizó
     */
    public boolean isAutorizaDatos() {
        return autorizaDatos;
    }

    @Override
    public String toString() {
        return nombre;
    }
}
