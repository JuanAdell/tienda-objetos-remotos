package tienda.cliente;

import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CountDownLatch;

import tienda.api.Producto;
import tienda.api.ProductosRemoto;
import tienda.api.Resultado;
import tienda.api.UsuariosRemoto;

/**
 * Prueba de concurrencia: varios clientes (hilos) registran usuarios e
 * insertan productos a la vez. Despues comprobamos que no se perdio ninguna
 * escritura y que no hay identificadores repetidos.
 * Uso: java tienda.cliente.PruebaConcurrencia [hilos] [productosPorHilo]
 */
public class PruebaConcurrencia {

    public static void main(String[] args) throws Exception {
        final int hilos = args.length > 0 ? Integer.parseInt(args[0]) : 10;
        final int porHilo = args.length > 1 ? Integer.parseInt(args[1]) : 5;

        Registry reg = LocateRegistry.getRegistry("localhost", 1099);
        final UsuariosRemoto usuarios = (UsuariosRemoto) reg.lookup("UsuariosRemoto");
        final ProductosRemoto productos = (ProductosRemoto) reg.lookup("ProductosRemoto");

        final long marca = System.currentTimeMillis() % 100000;
        final CountDownLatch salida = new CountDownLatch(1);
        final CountDownLatch fin = new CountDownLatch(hilos);
        final int[] usuariosCreados = {0};
        final int[] productosCreados = {0};

        String tokenLector;
        // usuario auxiliar para poder leer al final
        usuarios.registerNewUser("lector" + marca, "Clave123*", "l@x.es", "l@x.es", "600000000");
        tokenLector = usuarios.doUserLogin("lector" + marca, "Clave123*").getDato();
        int antes = productos.showProductsInShop(tokenLector).size();

        for (int h = 0; h < hilos; h++) {
            final int n = h;
            new Thread(() -> {
                try {
                    salida.await(); // todos arrancan a la vez
                    String u = "hilo" + marca + "x" + n;
                    Resultado alta = usuarios.registerNewUser(u, "Clave123*", u + "@x.es", u + "@x.es", "611111111");
                    Resultado login = usuarios.doUserLogin(u, "Clave123*");
                    synchronized (usuariosCreados) { if (alta.isOk() && login.isOk()) usuariosCreados[0]++; }
                    for (int k = 0; k < porHilo; k++) {
                        Resultado r = productos.insertProductInShop(login.getDato(), "Prod-" + n + "-" + k, 1.0 + k);
                        synchronized (productosCreados) { if (r.isOk()) productosCreados[0]++; }
                    }
                } catch (Exception e) {
                    System.out.println("Hilo " + n + " fallo: " + e);
                } finally {
                    fin.countDown();
                }
            }).start();
        }
        long t0 = System.nanoTime();
        salida.countDown();
        fin.await();
        long ms = (System.nanoTime() - t0) / 1_000_000;

        List<Producto> despues = productos.showProductsInShop(tokenLector);
        Set<Integer> ids = new HashSet<>();
        for (Producto p : despues) ids.add(p.getId());

        System.out.println("Hilos: " + hilos + ", productos por hilo: " + porHilo + ", tiempo: " + ms + " ms");
        System.out.println("Usuarios creados y logueados: " + usuariosCreados[0] + " / " + hilos);
        System.out.println("Inserciones OK: " + productosCreados[0] + " / " + (hilos * porHilo));
        System.out.println("Productos antes: " + antes + ", despues: " + despues.size()
                + " (esperado " + (antes + hilos * porHilo) + ")");
        System.out.println("Ids distintos: " + ids.size() + " de " + despues.size());
        boolean ok = usuariosCreados[0] == hilos && productosCreados[0] == hilos * porHilo
                && despues.size() == antes + hilos * porHilo && ids.size() == despues.size();
        System.out.println(ok ? "RESULTADO: CORRECTO (sin escrituras perdidas ni ids repetidos)"
                              : "RESULTADO: FALLO DE CONCURRENCIA");
        System.exit(0);
    }
}
