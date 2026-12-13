package co.agroinsumos.agrocontrol.datos;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Guarda la base de datos serializada en un archivo local. Cumple el mismo
 * papel que el localStorage del prototipo web.
 */
public class ArchivoPersistencia implements Persistencia {

    private static final Logger LOG = Logger.getLogger(ArchivoPersistencia.class.getName());

    private final Path archivo;

    /**
     * Crea la persistencia sobre el archivo indicado.
     *
     * @param archivo ruta del archivo de datos
     */
    public ArchivoPersistencia(Path archivo) {
        this.archivo = archivo;
    }

    /**
     * Carga los datos del archivo; si no existe o está dañado, crea los datos
     * de demostración y los guarda.
     *
     * @return base de datos
     */
    @Override
    public BaseDatos cargar() {
        BaseDatos baseDatos = null;
        if (Files.exists(archivo)) {
            try (InputStream entrada = Files.newInputStream(archivo);
                 ObjectInputStream lector = new ObjectInputStream(entrada)) {
                baseDatos = (BaseDatos) lector.readObject();
            } catch (IOException e) {
                LOG.log(Level.WARNING, String.format("No se pudo leer %s", archivo), e);
            } catch (ClassNotFoundException e) {
                LOG.log(Level.WARNING, "El archivo de datos tiene un formato desconocido", e);
            }
        }
        if (baseDatos == null) {
            baseDatos = DatosDemo.crear(LocalDateTime.now());
            guardar(baseDatos);
        }
        return baseDatos;
    }

    /**
     * Escribe la base de datos en el archivo.
     *
     * @param baseDatos datos a guardar
     */
    @Override
    public void guardar(BaseDatos baseDatos) {
        try (OutputStream salida = Files.newOutputStream(archivo);
             ObjectOutputStream escritor = new ObjectOutputStream(salida)) {
            escritor.writeObject(baseDatos);
        } catch (IOException e) {
            LOG.log(Level.WARNING, String.format("No se pudo guardar %s", archivo), e);
        }
    }
}
