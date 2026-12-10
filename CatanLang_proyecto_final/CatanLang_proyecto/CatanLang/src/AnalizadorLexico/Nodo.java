package AnalizadorLexico;

import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * Nodo del árbol sintáctico: un no terminal (<expresion>, <factor>, ...) con sus hijos,
 * o una hoja con un token del programa.
 */
public class Nodo implements CatanParserConstants {

    public final String nombre;      // no terminal, o terminal de la gramática (id, entero, ladron, ...)
    public final Token token;        // solo en las hojas; null en ε
    public final boolean hoja;
    public final List<Nodo> hijos = new ArrayList<Nodo>();

    /** Nodo de un no terminal. */
    public Nodo(String noTerminal) {
        this(noTerminal, null, false);
    }

    /** Hoja con un token del programa. */
    public Nodo(Token t) {
        this(terminal(t), t, true);
    }

    private Nodo(String nombre, Token token, boolean hoja) {
        this.nombre = nombre;
        this.token = token;
        this.hoja = hoja;
    }

    /** Hoja ε: la producción no genera nada. */
    public static Nodo vacio() {
        return new Nodo("ε", null, true);
    }

    /** Nombre del terminal en la gramática; las palabras reservadas y los símbolos se nombran por su lexema. */
    static String terminal(Token t) {
        switch (t.kind) {
            case IDENTIFICADOR:    return "id";
            case ASIGNACION:       return "asig";
            case LITERAL_ENTERO:   return "entero";
            case LITERAL_DECIMAL:  return "decimal";
            case LITERAL_CADENA:   return "cadena";
            case LITERAL_CARACTER: return "caracter";
            default:               return t.image;
        }
    }

    /** Indica si la hoja debe mostrar también su lexema (id: cartas, entero: 7, ...). */
    private boolean conLexema() {
        return token != null && !nombre.equals(token.image);
    }


    /* ---------------------------------------------------------------------
     *  Impresión en consola
     * ------------------------------------------------------------------- */

    /** Dibuja el árbol con sangría, una línea por nodo. */
    public void imprimir(PrintStream out, String margen) {
        out.println(margen + etiqueta());
        imprimirHijos(out, margen);
    }

    private void imprimirHijos(PrintStream out, String prefijo) {
        for (int i = 0; i < hijos.size(); i++) {
            boolean ultimo = (i == hijos.size() - 1);
            Nodo h = hijos.get(i);
            out.println(prefijo + (ultimo ? "\\-- " : "+-- ") + h.etiqueta());
            h.imprimirHijos(out, prefijo + (ultimo ? "    " : "|   "));
        }
    }

    private String etiqueta() {
        if (hoja && token == null) return "epsilon";
        return conLexema() ? nombre + ": " + token.image : nombre;
    }


    /* ---------------------------------------------------------------------
     *  Exportación a Graphviz (DOT)
     * ------------------------------------------------------------------- */

    /** Devuelve el árbol en formato DOT; la imagen se obtiene con  dot -Tpng arbol.dot -o arbol.png */
    public String aDot() {
        StringBuilder sb = new StringBuilder();
        sb.append("digraph arbol {\n");
        sb.append("  graph [ordering=out, nodesep=0.18, ranksep=0.32, bgcolor=\"white\"];\n");
        sb.append("  node [fontname=\"Helvetica\", fontsize=11, shape=plaintext, height=0.25, margin=\"0.06,0.02\"];\n");
        sb.append("  edge [color=\"#555555\", arrowhead=none, penwidth=0.9];\n");
        aDot(sb, new int[] {0});
        sb.append("}\n");
        return sb.toString();
    }

    private int aDot(StringBuilder sb, int[] contador) {
        int id = contador[0]++;
        sb.append("  n").append(id).append(" [label=");
        if (!hoja) {
            sb.append("\"").append(nombre).append("\", shape=box, style=\"rounded,filled\", "
                    + "fillcolor=\"#E8EEF4\", color=\"#9FB3C8\", fontsize=10");
        } else if (token == null) {
            sb.append("\"ε\", fontcolor=\"#666666\"");
        } else if (conLexema()) {
            sb.append("<<B>").append(html(nombre)).append("</B><BR/><FONT POINT-SIZE=\"9\" COLOR=\"#A61C00\">")
              .append(html(token.image)).append("</FONT>>, fontcolor=\"#0B5394\"");
        } else {
            sb.append("<<B>").append(html(nombre)).append("</B>>, fontcolor=\"#0B5394\"");
        }
        sb.append("];\n");
        for (Nodo h : hijos) {
            int hijo = h.aDot(sb, contador);
            sb.append("  n").append(id).append(" -> n").append(hijo).append(";\n");
        }
        return id;
    }

    private static String html(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
