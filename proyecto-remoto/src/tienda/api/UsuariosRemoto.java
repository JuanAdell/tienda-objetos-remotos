package tienda.api;

import java.rmi.Remote;
import java.rmi.RemoteException;

/** Objeto remoto encargado de la gestion de usuarios. */
public interface UsuariosRemoto extends Remote {

    /**
     * Comprueba las credenciales contra el JSON de usuarios.
     * Si son correctas, Resultado.getDato() contiene el token de sesion.
     */
    Resultado doUserLogin(String usuario, String password) throws RemoteException;

    /** Da de alta un usuario nuevo validando todos los campos en el servidor. */
    Resultado registerNewUser(String usuario, String password, String email,
                              String confirmacionEmail, String telefono) throws RemoteException;

    /** Invalida el token de sesion. */
    void doUserLogout(String token) throws RemoteException;
}
