package tienda.servidor;

import java.nio.file.Path;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;

/**
 * Arranque del servidor: uso  java tienda.servidor.Servidor [puerto] [carpetaDatos]
 */
public class Servidor {

    public static final String NOMBRE_USUARIOS = "UsuariosRemoto";
    public static final String NOMBRE_PRODUCTOS = "ProductosRemoto";

    public static void main(String[] args) {
        int puerto = args.length > 0 ? Integer.parseInt(args[0]) : 1099;
        Path carpeta = Path.of(args.length > 1 ? args[1] : "datos");

        try {
            AlmacenJson usuarios = new AlmacenJson(carpeta.resolve("usuarios.json"));
            AlmacenJson productos = new AlmacenJson(carpeta.resolve("productos.json"));
            Sesiones sesiones = new Sesiones();

            Registry registro = LocateRegistry.createRegistry(puerto);
            registro.rebind(NOMBRE_USUARIOS, new UsuariosRemotoImpl(usuarios, sesiones));
            registro.rebind(NOMBRE_PRODUCTOS, new ProductosRemotoImpl(productos, sesiones));

            System.out.println("Servidor de la tienda listo en el puerto " + puerto
                    + " (datos en " + carpeta.toAbsolutePath() + ")");
        } catch (Exception e) {
            System.err.println("No se pudo arrancar el servidor: " + e);
            e.printStackTrace();
            System.exit(1);
        }
    }
}
