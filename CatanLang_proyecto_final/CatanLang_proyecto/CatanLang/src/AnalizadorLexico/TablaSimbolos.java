package AnalizadorLexico;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;

/**
 * Tabla de símbolos con ámbitos anidados (una pila de tablas hash).
 */
public class TablaSimbolos {

    private final LinkedList<Map<String, Simbolo>> ambitos = new LinkedList<Map<String, Simbolo>>();
    private final LinkedList<String> nombres = new LinkedList<String>();
    public final List<Simbolo> todos = new ArrayList<Simbolo>();   // para el reporte final

    public TablaSimbolos() {
        abrirAmbito("Programa");
    }

    public void abrirAmbito(String nombre) {
        ambitos.push(new HashMap<String, Simbolo>());
        nombres.push(nombre);
    }

    public void cerrarAmbito() {
        if (ambitos.size() > 1) {
            ambitos.pop();
            nombres.pop();
        }
    }

    /** Declara en el ámbito actual; devuelve null si el nombre ya existe en ese ámbito. */
    public Simbolo declarar(String nombre, String tipo, String categoria, int linea, boolean inicializada) {
        Map<String, Simbolo> actual = ambitos.peek();
        if (actual.containsKey(nombre)) return null;
        Simbolo s = new Simbolo(nombre, tipo, categoria, nombres.peek(), linea, inicializada);
        actual.put(nombre, s);
        todos.add(s);
        return s;
    }

    /** Busca desde el ámbito más interno hacia el global. */
    public Simbolo buscar(String nombre) {
        for (Map<String, Simbolo> m : ambitos)
            if (m.containsKey(nombre)) return m.get(nombre);
        return null;
    }
}
