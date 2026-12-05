package tienda.servidor;

import java.util.regex.Pattern;

/**
 * Reglas de validacion del alta de usuario. Estan en el servidor (no solo
 * en el cliente) porque cualquier cliente RMI podria saltarse las del menu.
 * Cada metodo devuelve null si es valido o el mensaje de error.
 */
public final class Validador {

    private static final Pattern USUARIO = Pattern.compile("^[A-Za-z0-9]+$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern TELEFONO = Pattern.compile("^[0-9]{9,}$");

    private Validador() { }

    public static String usuario(String u) {
        if (u == null || !USUARIO.matcher(u).matches()) {
            return "El nombre de usuario debe ser alfanumerico (solo letras y digitos).";
        }
        return null;
    }

    public static String password(String p) {
        if (p == null || p.length() < 8) {
            return "La password debe tener al menos 8 caracteres.";
        }
        boolean mayus = false, digito = false, especial = false;
        for (char c : p.toCharArray()) {
            if (Character.isUpperCase(c)) mayus = true;
            else if (Character.isDigit(c)) digito = true;
            else if (c == '*' || c == '&' || c == '%') especial = true;
        }
        if (!mayus)    return "La password debe contener al menos una mayuscula.";
        if (!digito)   return "La password debe contener al menos un digito.";
        if (!especial) return "La password debe contener alguno de estos caracteres: * & %";
        return null;
    }

    public static String email(String e, String confirmacion) {
        if (e == null || !EMAIL.matcher(e).matches()) {
            return "El email no tiene un formato valido.";
        }
        if (!e.equals(confirmacion)) {
            return "El email y su confirmacion no coinciden.";
        }
        return null;
    }

    public static String telefono(String t) {
        if (t == null || !TELEFONO.matcher(t).matches()) {
            return "El telefono debe tener al menos 9 digitos (solo numeros).";
        }
        return null;
    }
}
