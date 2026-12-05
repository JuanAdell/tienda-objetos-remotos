package tienda.servidor;

import java.nio.charset.StandardCharsets;
import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import tienda.api.Resultado;
import tienda.api.UsuariosRemoto;

/**
 * usuarios.json:
 * { "ana01": { "password": "salt$hash", "email": "...", "telefono": "..." } }
 * La clave es el nombre de usuario. La password no se guarda en claro:
 * SHA-256 con sal aleatoria por usuario.
 */
public class UsuariosRemotoImpl extends UnicastRemoteObject implements UsuariosRemoto {

    private static final long serialVersionUID = 1L;
    private static final SecureRandom RANDOM = new SecureRandom();

    private final transient AlmacenJson almacen;
    private final transient Sesiones sesiones;

    public UsuariosRemotoImpl(AlmacenJson almacen, Sesiones sesiones) throws RemoteException {
        super();
        this.almacen = almacen;
        this.sesiones = sesiones;
    }

    @Override
    @SuppressWarnings("unchecked")
    public Resultado doUserLogin(String usuario, String password) throws RemoteException {
        if (usuario == null || password == null) {
            return Resultado.error("Usuario o password incorrectos.");
        }
        boolean correcto = almacen.consultar(datos -> {
            Object u = datos.get(usuario);
            if (!(u instanceof Map)) return false;
            String guardada = (String) ((Map<String, Object>) u).get("password");
            return guardada != null && comprobar(password, guardada);
        });
        if (!correcto) {
            // mismo mensaje si falla el usuario o la password (no dar pistas)
            return Resultado.error("Usuario o password incorrectos.");
        }
        String token = sesiones.abrir(usuario);
        System.out.println("[login] " + usuario);
        return Resultado.ok("Bienvenido, " + usuario + ".", token);
    }

    @Override
    public Resultado registerNewUser(String usuario, String password, String email,
                                     String confirmacionEmail, String telefono) throws RemoteException {
        String error = Validador.usuario(usuario);
        if (error == null) error = Validador.password(password);
        if (error == null) error = Validador.email(email, confirmacionEmail);
        if (error == null) error = Validador.telefono(telefono);
        if (error != null) return Resultado.error(error);

        // comprobar existencia y guardar en la misma seccion critica
        boolean creado = almacen.modificar(datos -> {
            for (String existente : datos.keySet()) {
                if (existente.equalsIgnoreCase(usuario)) return false;
            }
            Map<String, Object> ficha = new LinkedHashMap<>();
            ficha.put("password", cifrar(password));
            ficha.put("email", email);
            ficha.put("telefono", telefono);
            datos.put(usuario, ficha);
            return true;
        });
        if (!creado) return Resultado.error("Ya existe un usuario con ese nombre.");
        System.out.println("[alta] " + usuario);
        return Resultado.ok("Usuario '" + usuario + "' registrado correctamente.");
    }

    @Override
    public void doUserLogout(String token) throws RemoteException {
        sesiones.cerrar(token);
    }

    // ---------------------------------------------------------- hashing

    private static String cifrar(String password) {
        byte[] sal = new byte[16];
        RANDOM.nextBytes(sal);
        String s = Base64.getEncoder().encodeToString(sal);
        return s + "$" + hash(s, password);
    }

    private static boolean comprobar(String password, String guardada) {
        int pos = guardada.indexOf('$');
        if (pos < 0) return false;
        String sal = guardada.substring(0, pos);
        String esperado = guardada.substring(pos + 1);
        return MessageDigest.isEqual(
                hash(sal, password).getBytes(StandardCharsets.UTF_8),
                esperado.getBytes(StandardCharsets.UTF_8));
    }

    private static String hash(String sal, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return Base64.getEncoder().encodeToString(
                    md.digest((sal + password).getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e); // SHA-256 siempre esta en el JDK
        }
    }
}
