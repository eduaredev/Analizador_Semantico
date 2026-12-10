package AnalizadorLexico;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import javax.swing.JFileChooser;
import javax.swing.filechooser.FileNameExtensionFilter;

/**
 * Ejecuta el analizador léxico de CatanLang sobre un archivo .catan
 * y muestra en consola cada token reconocido.
 *
 * Uso:  java AnalizadorLexico.AnalisisLexico [archivo.catan]
 * Si no se indica archivo, se abre un selector de archivos.
 */
public class AnalisisLexico implements CatanParserConstants {

    public static void main(String[] args) throws Exception {
        File archivo = (args.length > 0) ? new File(args[0]) : elegirArchivo();
        if (archivo == null) {
            System.out.println("No se seleccionó ningún archivo.");
            return;
        }

        System.out.println("== Analisis Lexico ==\n");
        System.out.println("Archivo: " + archivo.getPath() + "\n");

        try (Reader lector = new InputStreamReader(new FileInputStream(archivo), StandardCharsets.UTF_8)) {
            CatanParserTokenManager tm = new CatanParserTokenManager(new SimpleCharStream(lector));

            for (Token t = tm.getNextToken(); t.kind != EOF; t = tm.getNextToken()) {
                System.out.printf("TOKEN: %-22s <%2d>  %s%n", t.image, t.kind, categoria(t.kind));
            }

            System.out.println();
            if (tm.erroresLexicos.isEmpty()) {
                System.out.println("Se analizo correctamente el archivo.");
            } else {
                for (ErrorCompilacion e : tm.erroresLexicos) {
                    System.out.printf("ERROR LEXICO %s (linea %d, columna %d): %s%n",
                            e.codigo, e.linea, e.columna, e.mensaje);
                }
                System.out.println("Se encontraron " + tm.erroresLexicos.size() + " error(es) lexico(s).");
            }
        }
    }

    /** Agrupa cada token en su componente léxico, según la tabla del lenguaje. */
    static String categoria(int kind) {
        switch (kind) {
            case PR_INICIAR:        return "PR_INICIAR";
            case PR_FINAL:          return "PR_FINAL";
            case PAJA: case PIEDRA: case MADERA: case ARCILLA: case OVEJA:
                                    return "TIPO_DATO";
            case PR_CONSTANTE:      return "PR_CONSTANTE";
            case LADRON: case TURNO: case PUERTO: case HASTA_QUE:
                                    return "ESTRUCTURA_CONTROL";
            case JUNTA: case QUITA: case COSECHA: case REPARTE:
                                    return "OP_ARITMETICO";
            case CAMBIA: case NO_CAMBIA: case MAS_QUE: case MENOS_QUE:
                                    return "OP_RELACIONAL";
            case POBLADO: case DESIERTO:
                                    return "VALOR_BOOLEANO";
            case PRESUME:           return "FUNCION_IMPRIMIR";
            case DE: case HASTA:    return "PALABRA_ENLACE";
            case IDENTIFICADOR:     return "IDENTIFICADOR";
            case LITERAL_ENTERO:    return "LITERAL_ENTERO";
            case LITERAL_DECIMAL:   return "LITERAL_DECIMAL";
            case LITERAL_CADENA:    return "LITERAL_CADENA";
            case LITERAL_CARACTER:  return "LITERAL_CARACTER";
            case ASIGNACION:        return "ASIGNACION";
            case LLAVE_ABRE:        return "LLAVE_ABRE";
            case LLAVE_CIERRA:      return "LLAVE_CIERRA";
            case PARENTESIS_ABRE:   return "PARENTESIS_ABRE";
            case PARENTESIS_CIERRA: return "PARENTESIS_CIERRA";
            default:                return tokenImage[kind];
        }
    }

    private static File elegirArchivo() {
        JFileChooser selector = new JFileChooser(new File("."));
        selector.setDialogTitle("Selecciona un programa CatanLang");
        selector.setFileFilter(new FileNameExtensionFilter("Programas CatanLang (*.catan, *.txt)", "catan", "txt"));
        return selector.showOpenDialog(null) == JFileChooser.APPROVE_OPTION ? selector.getSelectedFile() : null;
    }
}
