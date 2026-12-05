package tienda.api;

/** Se lanza cuando se invoca una operacion de productos sin una sesion valida. */
public class AccesoDenegadoException extends Exception {
    private static final long serialVersionUID = 1L;

    public AccesoDenegadoException(String mensaje) {
        super(mensaje);
    }
}
