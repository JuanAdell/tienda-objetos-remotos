package tienda.servidor;

import java.io.UncheckedIOException;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.ProviderException;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import tienda.api.Resultado;
import tienda.api.UsuariosRemoto;

/**
 * Registro y login sin distinguir mayusculas en el nombre de usuario.
 * Cada ficha conserva password, email y telefono. El campo password contiene
 * {@code pbkdf2$600000$salBase64$hashBase64}, con sal individual y HMAC-SHA256.
 */
public class UsuariosRemotoImpl extends UnicastRemoteObject implements UsuariosRemoto {

    private static final long serialVersionUID = 1L;
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int ITERACIONES = 600_000;
    private static final int BYTES_SAL = 16;
    private static final int BITS_HASH = 256;
    private static final String PREFIJO = "pbkdf2$" + ITERACIONES + "$";
    private static final String CREDENCIALES_INCORRECTAS = "Usuario o password incorrectos.";

    private final transient AlmacenJson almacen;
    private final transient Sesiones sesiones;

    public UsuariosRemotoImpl(AlmacenJson almacen, Sesiones sesiones) throws RemoteException {
        super();
        this.almacen = almacen;
        this.sesiones = sesiones;
    }

    @Override
    public Resultado doUserLogin(String usuario, String password) throws RemoteException {
        if (Validador.usuario(usuario) != null || password == null) {
            return Resultado.error(CREDENCIALES_INCORRECTAS);
        }
        Map.Entry<String, String> cuenta;
        try {
            cuenta = almacen.consultar(datos -> {
                String nombre = buscarNombre(datos, usuario);
                if (nombre == null) return null;
                Object ficha = datos.get(nombre);
                if (!(ficha instanceof Map)) throw new IllegalArgumentException();
                Object credencial = ((Map<?, ?>) ficha).get("password");
                if (!(credencial instanceof String)) throw new IllegalArgumentException();
                return Map.entry(nombre, (String) credencial);
            });
            if (cuenta == null || !comprobar(password, cuenta.getValue())) {
                return Resultado.error(CREDENCIALES_INCORRECTAS);
            }
        } catch (UncheckedIOException | SecurityException e) {
            throw fallo("login", "almacenamiento");
        } catch (IllegalArgumentException | StringIndexOutOfBoundsException e) {
            throw fallo("login", "datos");
        } catch (GeneralSecurityException | ProviderException e) {
            throw fallo("login", "criptografia");
        }
        String nombre = cuenta.getKey();
        String token = sesiones.abrir(nombre);
        System.out.println("[login] correcto");
        return Resultado.ok("Bienvenido, " + nombre + ".", token);
    }

    private static String buscarNombre(Map<String, Object> datos, String usuario) {
        if (datos.containsKey(usuario)) return usuario;
        for (String clave : datos.keySet()) {
            if (clave.equalsIgnoreCase(usuario)) return clave;
        }
        return null;
    }

    @Override
    public Resultado registerNewUser(String usuario, String password, String email,
                                     String confirmacionEmail, String telefono) throws RemoteException {
        String error = Validador.usuario(usuario);
        if (error == null) error = Validador.password(password);
        if (error == null) error = Validador.email(email, confirmacionEmail);
        if (error == null) error = Validador.telefono(telefono);
        if (error != null) return Resultado.error(error);

        boolean creado;
        try {
            String credencial = crearCredencial(password);
            // Comprobar el duplicado e insertar en la misma seccion critica.
            creado = almacen.modificar(datos -> {
                if (buscarNombre(datos, usuario) != null) return false;
                Map<String, Object> ficha = new LinkedHashMap<>();
                ficha.put("password", credencial);
                ficha.put("email", email);
                ficha.put("telefono", telefono);
                datos.put(usuario, ficha);
                return true;
            });
        } catch (UncheckedIOException | SecurityException e) {
            throw fallo("alta", "almacenamiento");
        } catch (IllegalArgumentException | StringIndexOutOfBoundsException e) {
            throw fallo("alta", "datos");
        } catch (GeneralSecurityException | ProviderException e) {
            throw fallo("alta", "criptografia");
        }
        if (!creado) return Resultado.error("Ya existe un usuario con ese nombre.");
        System.out.println("[alta] correcto");
        return Resultado.ok("Usuario '" + usuario + "' registrado correctamente.");
    }

    @Override
    public void doUserLogout(String token) throws RemoteException {
        sesiones.cerrar(token);
    }

    private static RemoteException fallo(String operacion, String categoria) {
        System.err.println("[" + operacion + "] " + categoria);
        return new RemoteException("No se pudo completar la operacion. Intentalo mas tarde.");
    }

    private static String crearCredencial(String password) throws GeneralSecurityException {
        byte[] sal = new byte[BYTES_SAL];
        RANDOM.nextBytes(sal);
        Base64.Encoder base64 = Base64.getEncoder();
        return PREFIJO + base64.encodeToString(sal) + "$" + base64.encodeToString(derivar(password, sal));
    }

    private static boolean comprobar(String password, String guardada) throws GeneralSecurityException {
        if (!guardada.startsWith(PREFIJO)) throw new IllegalArgumentException();
        String[] campos = guardada.substring(PREFIJO.length()).split("\\$", 3);
        if (campos.length != 2) throw new IllegalArgumentException();
        byte[] sal = decodificar(campos[0], BYTES_SAL);
        byte[] esperado = decodificar(campos[1], BITS_HASH / Byte.SIZE);
        return MessageDigest.isEqual(derivar(password, sal), esperado);
    }

    private static byte[] decodificar(String campo, int longitud) {
        byte[] bytes = Base64.getDecoder().decode(campo);
        if (bytes.length != longitud || !Base64.getEncoder().encodeToString(bytes).equals(campo)) {
            throw new IllegalArgumentException();
        }
        return bytes;
    }

    private static byte[] derivar(String password, byte[] sal) throws GeneralSecurityException {
        char[] caracteres = password.toCharArray();
        PBEKeySpec spec = new PBEKeySpec(caracteres, sal, ITERACIONES, BITS_HASH);
        Arrays.fill(caracteres, '\0');
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } finally {
            spec.clearPassword();
        }
    }
}
