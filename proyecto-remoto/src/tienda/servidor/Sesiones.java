package tienda.servidor;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Tokens de sesion en memoria. ConcurrentHashMap porque lo usan varios hilos RMI. */
public class Sesiones {

    private final Map<String, String> tokens = new ConcurrentHashMap<>();

    public String abrir(String usuario) {
        String token = UUID.randomUUID().toString();
        tokens.put(token, usuario);
        return token;
    }

    public void cerrar(String token) {
        if (token != null) tokens.remove(token);
    }

    public boolean esValido(String token) {
        return token != null && tokens.containsKey(token);
    }
}
