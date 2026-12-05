package tienda.servidor;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Lector/escritor JSON minimo. Solo soporta lo que necesitamos para los
 * ficheros de la tienda: objetos, cadenas, numeros, booleanos y null.
 * Lo hicimos a mano para no depender de librerias externas (Gson/Jackson)
 * y que el proyecto compile solo con el JDK.
 */
public final class Json {

    private final String s;
    private int i = 0;

    private Json(String s) { this.s = s; }

    // ------------------------------------------------------------ lectura

    @SuppressWarnings("unchecked")
    public static Map<String, Object> parsearObjeto(String texto) {
        Json p = new Json(texto);
        p.saltarEspacios();
        Object o = p.valor();
        p.saltarEspacios();
        if (p.i != texto.length() || !(o instanceof Map)) {
            throw new IllegalArgumentException("El contenido no es un objeto JSON valido");
        }
        return (Map<String, Object>) o;
    }

    private Object valor() {
        saltarEspacios();
        if (i >= s.length()) throw error("fin de fichero inesperado");
        char c = s.charAt(i);
        switch (c) {
            case '{': return objeto();
            case '"': return cadena();
            case 't': literal("true"); return Boolean.TRUE;
            case 'f': literal("false"); return Boolean.FALSE;
            case 'n': literal("null"); return null;
            default:  return numero();
        }
    }

    private Map<String, Object> objeto() {
        Map<String, Object> m = new LinkedHashMap<>();
        i++; // '{'
        saltarEspacios();
        if (peek() == '}') { i++; return m; }
        while (true) {
            saltarEspacios();
            if (peek() != '"') throw error("se esperaba una clave");
            String clave = cadena();
            saltarEspacios();
            if (peek() != ':') throw error("se esperaba ':'");
            i++;
            m.put(clave, valor());
            saltarEspacios();
            char c = peek();
            i++;
            if (c == '}') return m;
            if (c != ',') throw error("se esperaba ',' o '}'");
        }
    }

    private String cadena() {
        StringBuilder sb = new StringBuilder();
        i++; // comilla de apertura
        while (i < s.length()) {
            char c = s.charAt(i++);
            if (c == '"') return sb.toString();
            if (c == '\\') {
                if (i >= s.length()) break;
                char e = s.charAt(i++);
                switch (e) {
                    case 'n': sb.append('\n'); break;
                    case 't': sb.append('\t'); break;
                    case 'r': sb.append('\r'); break;
                    case 'b': sb.append('\b'); break;
                    case 'f': sb.append('\f'); break;
                    case 'u':
                        sb.append((char) Integer.parseInt(s.substring(i, i + 4), 16));
                        i += 4;
                        break;
                    default:  sb.append(e); // \" \\ \/
                }
            } else {
                sb.append(c);
            }
        }
        throw error("cadena sin cerrar");
    }

    private Number numero() {
        int ini = i;
        while (i < s.length() && "+-0123456789.eE".indexOf(s.charAt(i)) >= 0) i++;
        if (ini == i) throw error("valor no reconocido");
        return Double.parseDouble(s.substring(ini, i));
    }

    private void literal(String l) {
        if (!s.startsWith(l, i)) throw error("se esperaba " + l);
        i += l.length();
    }

    private char peek() {
        if (i >= s.length()) throw error("fin de fichero inesperado");
        return s.charAt(i);
    }

    private void saltarEspacios() {
        while (i < s.length() && Character.isWhitespace(s.charAt(i))) i++;
    }

    private IllegalArgumentException error(String msg) {
        return new IllegalArgumentException("JSON mal formado en posicion " + i + ": " + msg);
    }

    // ----------------------------------------------------------- escritura

    public static String escribir(Map<String, Object> objeto) {
        StringBuilder sb = new StringBuilder();
        escribirValor(objeto, sb, 0);
        return sb.append('\n').toString();
    }

    @SuppressWarnings("unchecked")
    private static void escribirValor(Object v, StringBuilder sb, int nivel) {
        if (v == null) {
            sb.append("null");
        } else if (v instanceof String) {
            escribirCadena((String) v, sb);
        } else if (v instanceof Map) {
            Map<String, Object> m = (Map<String, Object>) v;
            if (m.isEmpty()) { sb.append("{}"); return; }
            sb.append("{\n");
            int n = 0;
            for (Map.Entry<String, Object> e : m.entrySet()) {
                sangria(sb, nivel + 1);
                escribirCadena(e.getKey(), sb);
                sb.append(": ");
                escribirValor(e.getValue(), sb, nivel + 1);
                if (++n < m.size()) sb.append(',');
                sb.append('\n');
            }
            sangria(sb, nivel);
            sb.append('}');
        } else {
            sb.append(v); // Number o Boolean
        }
    }

    private static void escribirCadena(String t, StringBuilder sb) {
        sb.append('"');
        for (char c : t.toCharArray()) {
            switch (c) {
                case '"':  sb.append("\\\""); break;
                case '\\': sb.append("\\\\"); break;
                case '\n': sb.append("\\n"); break;
                case '\r': sb.append("\\r"); break;
                case '\t': sb.append("\\t"); break;
                default:
                    if (c < 0x20) sb.append(String.format("\\u%04x", (int) c));
                    else sb.append(c);
            }
        }
        sb.append('"');
    }

    private static void sangria(StringBuilder sb, int nivel) {
        for (int k = 0; k < nivel; k++) sb.append("  ");
    }
}
