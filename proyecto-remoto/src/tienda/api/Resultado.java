package tienda.api;

import java.io.Serializable;

/**
 * Respuesta generica de las operaciones remotas. Se devuelve por valor
 * (Serializable) para que el cliente no dependa de excepciones para los
 * errores de negocio (usuario repetido, password debil, etc.).
 */
public class Resultado implements Serializable {
    private static final long serialVersionUID = 1L;

    private final boolean ok;
    private final String mensaje;
    private final String dato; // token de sesion, id del producto... segun la operacion

    public Resultado(boolean ok, String mensaje, String dato) {
        this.ok = ok;
        this.mensaje = mensaje;
        this.dato = dato;
    }

    public static Resultado ok(String mensaje) { return new Resultado(true, mensaje, null); }
    public static Resultado ok(String mensaje, String dato) { return new Resultado(true, mensaje, dato); }
    public static Resultado error(String mensaje) { return new Resultado(false, mensaje, null); }

    public boolean isOk() { return ok; }
    public String getMensaje() { return mensaje; }
    public String getDato() { return dato; }
}
