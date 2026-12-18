package analizador;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Proyecto: Analizador Léxico en Java (PHP)
 * Autor: Nathalie Enríquez 
 * Año: 2026
 */

    public class AnalizadorLexico {
        //se guardan las palabras que php utiliza

        private static final Set<String> RESERVADAS = new HashSet<>(Arrays.asList(
                "class", "function", "if", "while", "echo", "else", "continue", "for",
                "return", "public", "null", "false", "true", "trim", "foreach", "private",
                "Include", "print", "const", "do"));

        //revisa que el nombre de la variable empiece correctamente 
        private static final Pattern PATRON_IDENTIFICADOR = Pattern.compile("\\$[A-Za-z_][A-Za-z0-9_]*");

        //busca donde hay signos de dólar en el texto
        private static final Pattern PATRON_VARIABLE = Pattern.compile("\\$[^\\s=;,(){}]+");

        //son las listas para guardar los elementos y los errores que se encuentran
        private final List<Token> tokens = new ArrayList<>();
        private final List<RegistroError> errores = new ArrayList<>();

        //lee el archivo y revisa línea por línea
        public List<RegistroError> analizar(String contenido) {

            //limpia las listas antes de empezar a revisar un nuevo archivo
            tokens.clear();
            errores.clear();

            //se corta el texto por cada salto de línea 
            String[] lineas = contenido.split("\\r\\n|\\n|\\r", -1);

            //verifica que las etiquetas de php esten bien colocadas
            validarEtiquetas(contenido, lineas);

            //variable para saber si se esta dentro de un bloque php válido
            boolean dentroPhp = false;

            boolean comentarioAnterior = false;

            //recorre cada línea del archivo
            for (int numero = 1; numero <= lineas.length; numero++) {

                String linea = lineas[numero - 1];
                String textoLinea = linea.trim();

                int inicioCodigo = linea.indexOf("<?php");
                int cierre = linea.indexOf("?>");

                if (inicioCodigo >= 0) {
                    dentroPhp = true;
                }

                
                
                //revisa si hay texto después de un comentario
                if (dentroPhp && comentarioAnterior
                        && !textoLinea.isEmpty()
                        && textoLinea.matches("[a-zA-ZáéíóúÁÉÍÓÚñÑ ]+")) {

                    agregarError(202, numero,
                            "Texto no válido después de un comentario: " + textoLinea + ".");
                }

                //analiza el comentario de la línea 
                comentarioAnterior = dentroPhp
                        && buscarComentario(linea, inicioCodigo >= 0 ? inicioCodigo + 5 : 0,
                                cierre >= 0 ? cierre : linea.length()) >= 0;

                
                //analiza el código php
                if (dentroPhp) {
                    analizarLinea(linea, numero,
                            inicioCodigo >= 0 ? inicioCodigo + 5 : 0,
                            cierre >= 0 ? cierre : linea.length());
                }

                //finaliza el bloque php
                if (cierre >= 0) {
                    dentroPhp = false;
                    comentarioAnterior = false;
                }

            }

            return new ArrayList<>(errores);
        }

        //retorna los tokens encontrados
        public List<Token> getTokens() {
            return new ArrayList<>(tokens);
        }

        //verifica que la etiqueta de inicio y fin cumplan con las reglas 
        private void validarEtiquetas(String contenido, String[] lineas) {
            int primera = 0;

            //avanza ignorando espacios o saltos al inicio para encontrar el texto
            while (primera < contenido.length() && Character.isWhitespace(contenido.charAt(primera))) {
                primera++;
            }

            //si hay espacios o texto antes de php se guarda un error
            if (primera != 0 || !contenido.startsWith("<?php")) {
                int linea = contarLineas(contenido.substring(0, Math.min(primera, contenido.length())));
                agregarError(300, linea, "La etiqueta de apertura <?php debe ser exacta y estar al inicio del archivo.");
            }

            int apertura = contenido.indexOf("<?php");
            int cierre = contenido.indexOf("?>");

        //si faltará alguna etiqueta o estan en mal orden se guarda el error
        if (cierre < 0 || apertura < 0 || cierre < apertura) {
            agregarError(301, Math.max(1, lineas.length - 1), "No se encontró la etiqueta de cierre ?> dentro del bloque PHP.");
        } else {
            int cierreFinal = contenido.lastIndexOf("?>");
            //si hay texto después del cierre final se guarda un error
            if (cierreFinal != cierre || cierreFinal + 2 != contenido.length()) {
                int linea = contarLineas(contenido.substring(0, cierreFinal));
                agregarError(302, linea, "La etiqueta ?> debe aparecer una sola vez al final, sin espacios ni caracteres después.");
            }
        }
        
        //si hubiera otra etiqueta de apertura en medio del código se guarda el error 
        if (apertura >= 0 && contenido.indexOf("<?php", apertura + 5) >= 0) {
            agregarError(303, contarLineas(contenido.substring(0, contenido.indexOf("<?php", apertura + 5))),
                    "Se encontró una etiqueta de apertura <?php adicional.");
        }
    }

    //analiza lo que tiene cada línea y busca errores específicos en las variables
    private void analizarLinea(String linea, int numero, int desde, int hasta) {
        
        //elimina los comentarios de la línea para que no afecten la revisión
        int comentario = buscarComentario(linea, desde, hasta);
        int fin = comentario >= 0 ? comentario : hasta;
        String codigo = linea.substring(desde, fin);
        
        //se utiliza el patrón para buscar variables dentro del código 
        Matcher variables = PATRON_VARIABLE.matcher(codigo);
        
        while (variables.find()) {
            String lexema = variables.group();
            String despues = codigo.substring(variables.end()).stripLeading();
            
            //si la variable no tiene un signo de igual después pasa a la siguiente
            if (!despues.startsWith("=")) {
                continue;
            }
            
          
            
            //se valida si el nombre de la variable esta bien escrito según las reglas
            Matcher valido = PATRON_IDENTIFICADOR.matcher(lexema);
            boolean patron = valido.matches();
            
            //si el nombre esta mal estructurado genera un error 
            if (!patron) {
                agregarError(200, numero, "El identificador " + lexema + " debe iniciar con $ seguido de letra o guion bajo y continuar con letras, numeros o guion bajo.");
            } else {
                //si esta bien estructurado, verifica que no sea una palabra reservada
                String nombre = lexema.substring(1);
                if (RESERVADAS.contains(nombre)) {
                    agregarError(201, numero, "El identificador " + lexema + " usa la palabra reservada " + nombre + ".");
                }
            }
        }
            
        tokenizar(codigo, numero, desde);//se envía a tokenizar el resto del código de la línea
    }

    //busca si hay comentarios en la línea respetando las cadenas de texto
    private int buscarComentario(String linea, int desde, int hasta) {
        boolean enCadena = false;
        char comilla = 0;
        
        //recorre carácter por carácter buscando símbolos decomentario
        for (int i = desde; i < hasta; i++) {
            char actual = linea.charAt(i);
            
            //detecta si se encuentra dentro de un texto con comillas dobles o simples
            if ((actual == '"' || actual == '\'') && (i == desde || linea.charAt(i - 1) != '\\')) {
                if (!enCadena) { 
                    enCadena = true; 
                    comilla = actual; 
                } else if (actual == comilla) {
                    enCadena = false;
                }
            }
            
            //si no está dentro de comillas y encuentra un # o //, 
            if (!enCadena && (actual == '#' || (actual == '/' && i + 1 < hasta && linea.charAt(i + 1) == '/'))) {
                return i;//devuelve la posición donde empieza el comentario
            }
        }
        
        return -1;//si termina la línea sin comentarios devuelve -1
    }

    //se separa el texto de la línea en partes pequeñas para clasificarlas
    private void tokenizar(String codigo, int linea, int desplazamiento) {
        
        //es el patrón para reconocer números, palabras, operadores y cadenas
        Pattern patron = Pattern.compile("\\$[A-Za-z0-9_-]+|[A-Za-z_][A-Za-z0-9_]*|\\d+(?:\\.\\d+)?|\"(?:\\\\.|[^\"\\\\])*\"|'(?:\\\\.|[^'\\\\])*'|===|==|!=|<=|>=|\\+\\+|--|\\.|[=+*/<>!(),;{}\\[\\]]");
        Matcher coincidencias = patron.matcher(codigo);
        
        //recorre cada coincidencia para crear su token
        while (coincidencias.find()) {
            String lexema = coincidencias.group();
            String tipo = clasificar(lexema);
            tokens.add(new Token(tipo, lexema, linea, desplazamiento + coincidencias.start()));
        }
    }

    //clasifica la categoría a la cual pertenece cada palabra o símbolo encontrado
    private String clasificar(String lexema) {
        
        //si empieza con dólar es identificador de variable
        if (lexema.startsWith("$")) {
            return "IDENTIFICADOR";
        }     
        //si esta en el conjunto de palabras reservadas
        if (RESERVADAS.contains(lexema)) {
            return "PALABRA_RESERVADA";
        }       
        //si cumple con el formato de número entero o decimal
        if (lexema.matches("\\d+(?:\\.\\d+)?")) {
            return "NUMERO";
        }     
        //si esta encerrado entre comillas es una cadena de texto
        if (lexema.startsWith("\"") || lexema.startsWith("'")) {
            return "CADENA";
        }  
        //si es un signo de operacion o delimitador de código
        if (lexema.matches("[=+*/<>!(),;{}\\[\\].]+")) {
            return "OPERADOR_O_DELIMITADOR";
        }       
        //por defecto se toma como identificador de palabra general
        return "IDENTIFICADOR_DE_PALABRA";
    }

    //cuenta cuántas líneas tiene un texto para ubicar mejor los errores
    private int contarLineas(String texto) {
        int lineas = 1;
        
        for (int i = 0; i < texto.length(); i++) {
            if (texto.charAt(i) == '\n') {
                lineas++;
            }
        } 
        return lineas;
    }

    //guarda el error que se encontró junto con sus detalles en la lista
    private void agregarError(int codigo, int linea, String descripcion) {
        errores.add(new RegistroError(codigo, Math.max(1, linea), descripcion));
    }

    //crea el informe enumerando las líneas del código y agregando los errores al final
    public String crearInforme(String original, List<RegistroError> listaErrores) {
        StringBuilder salida = new StringBuilder();
        
        //separa el archivo original conservando sus saltos de línea originales
        String[] terminadores = original.split("(?<=\\n)|(?<=\\r)(?!\\n)", -1);
        int numero = 1;
        
        //recorre cada segmento para agregarle el número de línea al inicio
        for (String segmento : terminadores) {
            if (segmento.isEmpty()) {
                continue;
            }
            
            String fin = "";
            String cuerpo = segmento;
            
            //detecta el tipo de salto de línea para mantenerlo intacto
            if (cuerpo.endsWith("\r\n")) { 
                fin = "\r\n"; 
                cuerpo = cuerpo.substring(0, cuerpo.length() - 2); 
            } else if (cuerpo.endsWith("\n") || cuerpo.endsWith("\r")) { 
                fin = cuerpo.substring(cuerpo.length() - 1); 
                cuerpo = cuerpo.substring(0, cuerpo.length() - 1); 
            }
            
            //se agrega el número de línea de 4 dígitos seguido del texto
            salida.append(String.format("%04d", numero++)).append(cuerpo).append(fin);
        }
        
        //si la lista de errores no esta vacia se agregan al final del informe
        if (!listaErrores.isEmpty()) {
            if (salida.length() > 0 && salida.charAt(salida.length() - 1) != '\n' && salida.charAt(salida.length() - 1) != '\r') {
                salida.append(System.lineSeparator());
            }
            
            //coloca el encabezado de la sección de errores detectados
            salida.append(System.lineSeparator()).append("ERRORES DETECTADOS").append(System.lineSeparator());
            
            //recorre la lista de errores para escribirlos uno por uno
            for (RegistroError error : listaErrores) {
                salida.append(error.comoTexto()).append(System.lineSeparator());
            }
        }
             
        return salida.toString();//retorna el texto listo para guardarse en el archivo log
    }
    
} 
