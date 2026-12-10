package AnalizadorLexico;

/**
 * Reglas del sistema de tipos de CatanLang.
 */
public class Tipos implements CatanParserConstants {

    public static final String ERROR = "error";   // evita errores en cascada

    public static boolean esNumerico(String t) {
        return t.equals("paja") || t.equals("piedra");
    }

    public static boolean esEntero(String t) {
        return t.equals("paja") || t.equals(ERROR);
    }

    /** Tipo de dato de un literal según su token. */
    public static String deLiteral(int kind) {
        switch (kind) {
            case LITERAL_ENTERO:   return "paja";
            case LITERAL_DECIMAL:  return "piedra";
            case LITERAL_CADENA:   return "madera";
            case LITERAL_CARACTER: return "oveja";
            default:               return "arcilla";   // poblado, desierto
        }
    }

    /** Indica si un valor de tipo 'origen' puede guardarse en una variable de tipo 'destino'. */
    public static boolean asignable(String destino, String origen) {
        if (origen.equals(ERROR) || destino.equals(origen)) return true;
        return destino.equals("piedra") && origen.equals("paja");   // paja -> piedra
    }

    /** Tipo del resultado de una operación aritmética, o null si no es válida. */
    public static String aritmetica(String op, String a, String b) {
        if (a.equals(ERROR) || b.equals(ERROR)) return ERROR;
        if (op.equals("junta") && a.equals("madera") && b.equals("madera")) return "madera";
        if (!esNumerico(a) || !esNumerico(b)) return null;
        return (a.equals("piedra") || b.equals("piedra")) ? "piedra" : "paja";
    }

    /** Indica si la comparación 'a op b' es válida. */
    public static boolean comparables(String op, String a, String b) {
        if (a.equals(ERROR) || b.equals(ERROR)) return true;
        if (op.equals("mas_que") || op.equals("menos_que"))
            return esNumerico(a) && esNumerico(b);
        return a.equals(b) || (esNumerico(a) && esNumerico(b));
    }
}
