# CatanLang — Compilador Final

**CatanLang** es un lenguaje de programación diseñado e implementado en **Java** y **JavaCC 7.0.13**, inspirado en la temática del juego de mesa *Catan*. Esta versión final comprende el desarrollo completo del *Front-End* del compilador: análisis léxico, análisis sintáctico, análisis semántico con tabla de símbolos y generación de **árboles semánticos anotados (AST)**.

## Objetivo

Diseñar, especificar e implementar un compilador completo en su etapa de análisis capaz de reconocer la estructura gramatical, validar la coherencia lógica y construir el árbol semántico anotado de programas escritos en CatanLang (`.catan`), generando reportes detallados de tokens, tabla de símbolos, representación jerárquica del árbol y diagnósticos precisos de errores sin detener abruptamente la ejecución.

## Características Principales

### 1. Análisis Léxico (`CatanParserTokenManager` / `AnalisisLexico`)

* **Vocabulario temático:** Palabras reservadas y operadores representados mediante conceptos del juego en lugar de símbolos tradicionales (`paja`, `piedra`, `ladron`, `turno`, `junta`, `cosecha`, etc.).
* **Soporte UTF-8:** Configuración `UNICODE_INPUT = true` para aceptar acentos y caracteres especiales dentro de cadenas y comentarios.
* **Desambiguación automática:** Aplicación de coincidencia más larga (*longest match*) y prioridad por orden de declaración en JavaCC.
* **Recuperación léxica:** Detección y descarte de símbolos no reconocidos (`LEX01`) y cadenas sin cerrar (`LEX02`) con reporte de línea y columna.

### 2. Análisis Sintáctico (`CatanParser`)

* **Gramática LL(k) / BNF:** Validación de la estructura general del programa (`Iniciar { ... } Final`), declaraciones, constantes, asignaciones, condicionales (`ladron`), ciclos (`turno`, `hasta_que`), selección múltiple (`puerto`) e impresión (`presume`).
* **Traducción de errores:** Conversión de excepciones de JavaCC (`ParseException`) a códigos descriptivos en español (`SIN01` a `SIN12`).
* **Recuperación en modo pánico:** Sincronización automática ante errores de estructura para continuar evaluando el resto del código fuente.

### 3. Análisis Semántico y Tabla de Símbolos (`TablaSimbolos`, `Tipos`, `Simbolo`)

* **Gestión de ámbitos anidados:** Creación y destrucción dinámica de ámbitos locales para bloques de control (`ladron`, `turno`, `hasta_que`, `puerto`) sobre el ámbito global.
* **Comprobación de tipos:** Validación de compatibilidad en asignaciones y operaciones aritméticas/relacionales, incluyendo promoción implícita de entero (`paja`) a decimal (`piedra`) y concatenación de cadenas (`madera` con `junta`).
* **Reglas de integridad:**
  * Uso de variables no declaradas (`SEM01`) y redeclaración en el mismo ámbito (`SEM02`).
  * Protección contra modificación de constantes declaradas con `fija` (`SEM03`).
  * Exigencia de expresiones booleanas (`arcilla`) en condiciones (`SEM07`).
  * Control de tipos enteros en ciclos `turno` (`SEM08`) y validación de casos en `puerto` (`SEM09`, `SEM10`).
  * Detección de división literal entre cero (`SEM11`).
* **Advertencias:** Alertas por uso de variables antes de ser inicializadas (`ADV01`) y variables declaradas que nunca se utilizan (`ADV02`).

### 4. Árboles Semánticos / AST Anotado (`Nodo`)

* **Construcción jerárquica:** Generación dinámica de nodos durante el análisis sintáctico (`Programa`, `Declaracion`, `Constante`, `Asignacion`, `Si`, `Para`, `Mientras`, `Caso`, `Operacion`, `Literal`, `Identificador`, etc.).
* **Anotación de atributos semánticos:** Cada nodo del árbol almacena tanto su estructura sintáctica como su información semántica resuelta (tipos de dato inferidos o verificados, operadores y valores), permitiendo visualizar la jerarquía completa y la propagación de tipos del programa.

## Referencia Rápida del Lenguaje

| Concepto | CatanLang | Equivalente | Ejemplo |
| :--- | :--- | :--- | :--- |
| **Inicio / Fin** | `Iniciar { ... } Final` | `main() { ... }` | `Iniciar { ... } Final` |
| **Tipos de dato** | `paja`, `piedra`, `madera`, `arcilla`, `oveja` | `int`, `float`, `string`, `boolean`, `char` | `paja cartas = 7` |
| **Constantes** | `fija` | `const` | `fija paja MAX = 10` |
| **Asignación** | `=` o `$` | `=` | `oro $ 5` |
| **Condicional** | `ladron` | `if` | `ladron cartas mas_que 7 { ... }` |
| **Ciclo For** | `turno ... de ... hasta` | `for` | `turno paja i de 0 hasta 4 { ... }` |
| **Ciclo While** | `hasta_que` | `while` | `hasta_que activo { ... }` |
| **Switch / Case** | `puerto` | `switch / case` | `puerto dado { 7 { ... } }` |
| **Imprimir** | `presume(...)` | `printf(...)` | `presume("Hola Catan")` |
| **Booleanos** | `poblado`, `desierto` | `true`, `false` | `arcilla ok = poblado` |
| **Aritméticos** | `junta`, `quita`, `cosecha`, `reparte` | `+`, `-`, `*`, `/` | `a junta b` |
| **Relacionales** | `cambia`, `no_cambia?`, `mas_que`, `menos_que` | `==`, `!=`, `>`, `<` | `x no_cambia? 0` |

## Estructura del Proyecto

```text
CatanLang_proyecto/
└── CatanLang/
    ├── src/
    │   └── AnalizadorLexico/
    │       ├── Grammar.jj              # Definición léxica, sintáctica, semántica y construcción del AST
    │       ├── Compilador.java         # Orquestador principal (léxico, sintáctico, semántico y árbol)
    │       ├── Nodo.java               # Estructura y renderizado del árbol semántico anotado
    │       ├── AnalisisLexico.java     # Ejecutable independiente solo para la fase léxica
    │       ├── TablaSimbolos.java      # Manejo de ámbitos y registro de identificadores
    │       ├── Simbolo.java            # Modelo de datos para variables y constantes
    │       ├── Tipos.java              # Reglas de compatibilidad y verificación de tipos
    │       ├── ErrorCompilacion.java   # Estructura unificada de errores y advertencias
    │       └── javacc-7.0.13.jar       # Generador JavaCC
    └── ejemplos/
        ├── ejemplo.catan               # Programa válido sin errores
        ├── errores_lexicos.catan       # Casos de prueba para errores léxicos
        ├── errores_sintacticos.catan   # Casos de prueba para errores sintácticos
        └── errores_semanticos.catan    # Casos de prueba para errores semánticos y advertencias
```

## Requisitos, Compilación y Ejecución

### Requisitos previos

* **Java Development Kit (JDK)** versión 8 o superior (`javac` y `java` disponibles en la terminal).
* **JavaCC 7.0.13** (incluido como `javacc-7.0.13.jar` dentro de `src/AnalizadorLexico/`).

### Paso 1: Generar el analizador con JavaCC

*(Opcional si no se ha modificado `Grammar.jj`, ya que los archivos `.java` generados vienen incluidos).*

Abre una terminal, ubícate dentro de `CatanLang/src/AnalizadorLexico/` y ejecuta:

```bash
cd CatanLang/src/AnalizadorLexico
java -cp javacc-7.0.13.jar javacc Grammar.jj
```

### Paso 2: Compilar el código fuente en Java

Sube un nivel hasta la carpeta `src/` y compila todos los archivos `.java` con codificación UTF-8:

```bash
cd ..
javac -encoding UTF-8 AnalizadorLexico/*.java
```

### Paso 3: Ejecutar el compilador

Desde la carpeta `src/`, ejecuta la clase `Compilador` indicando el archivo `.catan` a analizar para visualizar los tokens, la tabla de símbolos, el árbol semántico y el diagnóstico de errores:

* **Probar un programa válido (y visualizar su árbol semántico completo):**
  ```bash
  java AnalizadorLexico.Compilador ../ejemplos/ejemplo.catan
  ```

* **Probar detección de errores:**
  ```bash
  java AnalizadorLexico.Compilador ../ejemplos/errores_lexicos.catan
  java AnalizadorLexico.Compilador ../ejemplos/errores_sintacticos.catan
  java AnalizadorLexico.Compilador ../ejemplos/errores_semanticos.catan
  ```

### Opciones adicionales de ejecución

* **Modo gráfico (Selector de archivos):** Ejecuta el compilador sin pasarle ruta de archivo para abrir una ventana exploradora (`JFileChooser`):
  ```bash
  java AnalizadorLexico.Compilador
  ```

* **Ocultar la impresión de tokens:** Agrega `--sin-tokens` para ir directamente al análisis sintáctico, la tabla de símbolos, el árbol semántico y el resumen de errores:
  ```bash
  java AnalizadorLexico.Compilador ../ejemplos/ejemplo.catan --sin-tokens
  ```

* **Ejecutar únicamente el Analizador Léxico:**
  ```bash
  java AnalizadorLexico.AnalisisLexico ../ejemplos/errores_lexicos.catan
  ```
