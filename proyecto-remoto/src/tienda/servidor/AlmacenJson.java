package tienda.servidor;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.function.Function;

/**
 * Acceso a un fichero JSON (clave-valor) desde varios hilos.
 * RMI atiende cada llamada en un hilo distinto, asi que todo acceso
 * al fichero pasa por un ReentrantReadWriteLock:
 *  - lectura: varios hilos a la vez
 *  - modificacion: un unico hilo, y lectura+escritura dentro de la misma
 *    seccion critica (si no, dos altas simultaneas se pisarian).
 */
public class AlmacenJson {

    private final Path ruta;
    private final ReentrantReadWriteLock cerrojo = new ReentrantReadWriteLock(true);

    public AlmacenJson(Path ruta) throws IOException {
        this.ruta = ruta;
        if (ruta.getParent() != null) Files.createDirectories(ruta.getParent());
        if (!Files.exists(ruta)) {
            Files.writeString(ruta, "{}\n", StandardCharsets.UTF_8);
        }
    }

    /** Operacion de solo lectura sobre el contenido. */
    public <T> T consultar(Function<Map<String, Object>, T> operacion) {
        cerrojo.readLock().lock();
        try {
            return operacion.apply(leer());
        } finally {
            cerrojo.readLock().unlock();
        }
    }

    /** Operacion que puede modificar el contenido; se guarda al terminar. */
    public <T> T modificar(Function<Map<String, Object>, T> operacion) {
        cerrojo.writeLock().lock();
        try {
            Map<String, Object> datos = leer();
            T resultado = operacion.apply(datos);
            guardar(datos);
            return resultado;
        } finally {
            cerrojo.writeLock().unlock();
        }
    }

    private Map<String, Object> leer() {
        try {
            String texto = Files.readString(ruta, StandardCharsets.UTF_8);
            if (texto.isBlank()) return new LinkedHashMap<>();
            return Json.parsearObjeto(texto);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo leer " + ruta, e);
        }
    }

    // Escribimos en un temporal y movemos: si el servidor se cae a mitad
    // de escritura el JSON original no queda a medias.
    private void guardar(Map<String, Object> datos) {
        try {
            Path tmp = ruta.resolveSibling(ruta.getFileName() + ".tmp");
            Files.writeString(tmp, Json.escribir(datos), StandardCharsets.UTF_8);
            try {
                Files.move(tmp, ruta, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (java.nio.file.AtomicMoveNotSupportedException ex) {
                Files.move(tmp, ruta, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo guardar " + ruta, e);
        }
    }
}
