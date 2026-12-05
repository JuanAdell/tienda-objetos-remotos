package tienda.api;

import java.rmi.Remote;
import java.rmi.RemoteException;
import java.util.List;

/** Objeto remoto encargado del catalogo de productos. Requiere sesion iniciada. */
public interface ProductosRemoto extends Remote {

    /** Crea un producto; en Resultado.getDato() se devuelve el identificador asignado. */
    Resultado insertProductInShop(String token, String nombre, double precio)
            throws RemoteException, AccesoDenegadoException;

    List<Producto> showProductsInShop(String token)
            throws RemoteException, AccesoDenegadoException;

    Resultado deleteProductoInShop(String token, int id)
            throws RemoteException, AccesoDenegadoException;
}
