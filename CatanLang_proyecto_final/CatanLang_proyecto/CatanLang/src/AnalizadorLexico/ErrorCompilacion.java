package AnalizadorLexico;

/**
 * Error o advertencia detectado en cualquier fase del compilador.
 */
public class ErrorCompilacion implements Comparable<ErrorCompilacion> {

    public final String fase;     // Lexico, Sintactico, Semantico, Advertencia
    public final String codigo;   // LEX01, SIN04, SEM02, ADV01, ...
    public final int linea, columna;
    public final String mensaje;

    public ErrorCompilacion(String fase, String codigo, int linea, int columna, String mensaje) {
        this.fase = fase;
        this.codigo = codigo;
        this.linea = linea;
        this.columna = columna;
        this.mensaje = mensaje;
    }

    public boolean esAdvertencia() {
        return fase.equals("Advertencia");
    }

    public int compareTo(ErrorCompilacion o) {
        return linea != o.linea ? linea - o.linea : columna - o.columna;
    }

    @Override
    public String toString() {
        String pos = columna > 0 ? String.format("L%d:C%d", linea, columna) : String.format("L%d", linea);
        return String.format("%-11s %-6s %-9s %s", fase, codigo, pos, mensaje);
    }
}
