package tienda.servidor;

import java.rmi.RemoteException;
import java.rmi.server.UnicastRemoteObject;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import tienda.api.AccesoDenegadoException;
import tienda.api.Producto;
import tienda.api.ProductosRemoto;
import tienda.api.Resultado;

/**
 * productos.json:
 * { "1": { "nombre": "Camiseta", "precio": 12.5 }, "2": { ... } }
 * La clave es el identificador (autoincremental: maximo actual + 1).
 */
public class ProductosRemotoImpl extends UnicastRemoteObject implements ProductosRemoto {

    private static final long serialVersionUID = 1L;

    private final transient AlmacenJson almacen;
    private final transient Sesiones sesiones;

    public ProductosRemotoImpl(AlmacenJson almacen, Sesiones sesiones) throws RemoteException {
        super();
        this.almacen = almacen;
        this.sesiones = sesiones;
    }

    private void exigirSesion(String token) throws AccesoDenegadoException {
        if (!sesiones.esValido(token)) {
            throw new AccesoDenegadoException("Sesion no valida. Inicia sesion primero.");
        }
    }

    @Override
    public Resultado insertProductInShop(String token, String nombre, double precio)
            throws RemoteException, AccesoDenegadoException {
        exigirSesion(token);
        if (nombre == null || nombre.isBlank()) {
            return Resultado.error("El nombre del producto no puede estar vacio.");
        }
        if (Double.isNaN(precio) || Double.isInfinite(precio) || precio <= 0) {
            return Resultado.error("El precio debe ser un numero mayor que 0.");
        }
        String nombreLimpio = nombre.trim();

        int id = almacen.modificar(datos -> {
            int max = 0;
            for (String k : datos.keySet()) {
                max = Math.max(max, Integer.parseInt(k));
            }
            int nuevo = max + 1;
            Map<String, Object> ficha = new LinkedHashMap<>();
            ficha.put("nombre", nombreLimpio);
            ficha.put("precio", Math.round(precio * 100.0) / 100.0);
            datos.put(String.valueOf(nuevo), ficha);
            return nuevo;
        });
        System.out.println("[producto+] id=" + id + " " + nombreLimpio);
        return Resultado.ok("Producto creado con id " + id + ".", String.valueOf(id));
    }

    @Override
    @SuppressWarnings("unchecked")
    public List<Producto> showProductsInShop(String token)
            throws RemoteException, AccesoDenegadoException {
        exigirSesion(token);
        List<Producto> lista = almacen.consultar(datos -> {
            List<Producto> r = new ArrayList<>();
            for (Map.Entry<String, Object> e : datos.entrySet()) {
                Map<String, Object> ficha = (Map<String, Object>) e.getValue();
                r.add(new Producto(Integer.parseInt(e.getKey()),
                        (String) ficha.get("nombre"),
                        ((Number) ficha.get("precio")).doubleValue()));
            }
            return r;
        });
        lista.sort(Comparator.comparingInt(Producto::getId));
        return lista;
    }

    @Override
    public Resultado deleteProductoInShop(String token, int id)
            throws RemoteException, AccesoDenegadoException {
        exigirSesion(token);
        boolean borrado = almacen.modificar(datos -> datos.remove(String.valueOf(id)) != null);
        if (!borrado) return Resultado.error("No existe ningun producto con id " + id + ".");
        System.out.println("[producto-] id=" + id);
        return Resultado.ok("Producto " + id + " eliminado.");
    }
}
