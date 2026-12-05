package tienda.api;

import java.io.Serializable;
import java.util.Locale;

public class Producto implements Serializable {
    private static final long serialVersionUID = 1L;

    private final int id;
    private final String nombre;
    private final double precio;

    public Producto(int id, String nombre, double precio) {
        this.id = id;
        this.nombre = nombre;
        this.precio = precio;
    }

    public int getId() { return id; }
    public String getNombre() { return nombre; }
    public double getPrecio() { return precio; }

    @Override
    public String toString() {
        return String.format(Locale.US, "[%d] %s - %.2f EUR", id, nombre, precio);
    }
}
