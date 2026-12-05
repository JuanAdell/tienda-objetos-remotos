package tienda.cliente;

import java.io.Console;
import java.rmi.NotBoundException;
import java.rmi.RemoteException;
import java.rmi.registry.LocateRegistry;
import java.rmi.registry.Registry;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

import tienda.api.AccesoDenegadoException;
import tienda.api.Producto;
import tienda.api.ProductosRemoto;
import tienda.api.Resultado;
import tienda.api.UsuariosRemoto;

/**
 * Proyecto de pruebas: menu por linea de comandos que invoca cada metodo
 * de los objetos remotos.  Uso: java tienda.cliente.Cliente [host] [puerto]
 */
public class Cliente {

    private static final Console consola = System.console();
    private static final Scanner teclado = consola == null ? new Scanner(System.in) : null;

    private static UsuariosRemoto usuarios;
    private static ProductosRemoto productos;
    private static String token = null;       // null = sin sesion
    private static String usuarioActual = null;

    public static void main(String[] args) {
        String host = args.length > 0 ? args[0] : "localhost";
        int puerto = args.length > 1 ? Integer.parseInt(args[1]) : 1099;

        try {
            Registry registro = LocateRegistry.getRegistry(host, puerto);
            usuarios = (UsuariosRemoto) registro.lookup("UsuariosRemoto");
            productos = (ProductosRemoto) registro.lookup("ProductosRemoto");
        } catch (RemoteException | NotBoundException e) {
            System.err.println("No se pudo conectar con el servidor " + host + ":" + puerto + " -> " + e);
            return;
        }

        boolean salir = false;
        while (!salir) {
            mostrarMenu();
            String opcion = leer("Opcion: ");
            if (opcion == null) break; // fin de entrada (EOF)
            try {
                switch (opcion) {
                    case "1": login(); break;
                    case "2": registro(); break;
                    case "3": insertar(); break;
                    case "4": mostrar(); break;
                    case "5": borrar(); break;
                    case "6": logout(); break;
                    case "0": salir = true; break;
                    default:  System.out.println("Opcion no valida.");
                }
            } catch (AccesoDenegadoException e) {
                System.out.println("ACCESO DENEGADO: " + e.getMessage());
                token = null;
                usuarioActual = null;
            } catch (RemoteException e) {
                System.out.println("Error de comunicacion con el servidor: " + e.getMessage());
            }
        }
        if (token != null) {
            try { usuarios.doUserLogout(token); } catch (RemoteException ignorada) { }
        }
        System.out.println("Hasta luego.");
    }

    private static void mostrarMenu() {
        System.out.println();
        System.out.println("=========== TIENDA VIRTUAL ===========");
        System.out.println(usuarioActual == null ? "Sesion: (no iniciada)" : "Sesion: " + usuarioActual);
        System.out.println("1. Iniciar sesion (doUserLogin)");
        System.out.println("2. Registrar usuario (registerNewUser)");
        System.out.println("3. Insertar producto (insertProductInShop)");
        System.out.println("4. Mostrar productos (showProductsInShop)");
        System.out.println("5. Borrar producto (deleteProductoInShop)");
        System.out.println("6. Cerrar sesion");
        System.out.println("0. Salir");
    }

    private static void login() throws RemoteException {
        String u = leer("Usuario: ");
        String p = leerPassword("Password: ");
        Resultado r = usuarios.doUserLogin(u, p);
        System.out.println((r.isOk() ? "[OK] " : "[ERROR] ") + r.getMensaje());
        if (r.isOk()) {
            token = r.getDato();
            usuarioActual = u;
        }
    }

    private static void registro() throws RemoteException {
        String u = leer("Nombre de usuario (alfanumerico): ");
        String p = leerPassword("Password (min 8, 1 mayuscula, 1 digito, 1 de * & %): ");
        String e = leer("Email: ");
        String ec = leer("Confirmar email: ");
        String t = leer("Telefono (min 9 digitos): ");
        Resultado r = usuarios.registerNewUser(u, p, e, ec, t);
        System.out.println((r.isOk() ? "[OK] " : "[ERROR] ") + r.getMensaje());
    }

    private static void insertar() throws RemoteException, AccesoDenegadoException {
        String nombre = leer("Nombre del producto: ");
        String txt = leer("Precio: ");
        double precio;
        try {
            precio = Double.parseDouble(txt.trim().replace(',', '.'));
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println("[ERROR] El precio no es un numero valido.");
            return;
        }
        Resultado r = productos.insertProductInShop(tokenOVacio(), nombre, precio);
        System.out.println((r.isOk() ? "[OK] " : "[ERROR] ") + r.getMensaje());
    }

    private static void mostrar() throws RemoteException, AccesoDenegadoException {
        List<Producto> lista = productos.showProductsInShop(tokenOVacio());
        if (lista.isEmpty()) {
            System.out.println("La tienda no tiene productos.");
            return;
        }
        System.out.println("--- Productos (" + lista.size() + ") ---");
        for (Producto p : lista) System.out.println(p);
    }

    private static void borrar() throws RemoteException, AccesoDenegadoException {
        String txt = leer("Id del producto a borrar: ");
        int id;
        try {
            id = Integer.parseInt(txt.trim());
        } catch (NumberFormatException | NullPointerException e) {
            System.out.println("[ERROR] El id debe ser un numero entero.");
            return;
        }
        Resultado r = productos.deleteProductoInShop(tokenOVacio(), id);
        System.out.println((r.isOk() ? "[OK] " : "[ERROR] ") + r.getMensaje());
    }

    private static void logout() throws RemoteException {
        if (token == null) {
            System.out.println("No hay ninguna sesion iniciada.");
            return;
        }
        usuarios.doUserLogout(token);
        token = null;
        usuarioActual = null;
        System.out.println("Sesion cerrada.");
    }

    // Si no hay sesion mandamos token vacio y es el servidor quien deniega
    // (asi se puede probar que la comprobacion esta realmente en el servidor).
    private static String tokenOVacio() {
        return token == null ? "" : token;
    }

    private static String leer(String texto) {
        if (consola != null) return consola.readLine("%s", texto);
        System.out.print(texto);
        return teclado.hasNextLine() ? teclado.nextLine() : null;
    }

    private static String leerPassword(String texto) {
        if (consola == null) {
            System.err.println("Sin consola interactiva. Si escribes aqui, la password puede quedar visible.");
            return leer(texto);
        }
        char[] caracteres = consola.readPassword("%s", texto);
        if (caracteres == null) return null;
        try {
            return new String(caracteres);
        } finally {
            Arrays.fill(caracteres, '\0');
        }
    }
}
