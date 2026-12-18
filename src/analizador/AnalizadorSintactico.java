package analizador;

import java.util.ArrayList;
import java.util.List;

/**
 * Proyecto: Analizador Léxico en Java (PHP)
 * Autor: Nathalie Enríquez 
 * Año: 2026
 */

public class AnalizadorSintactico {

    //son las listas para guardar los tokens y los errores
    private List<Token> tokens;
    private String[] lineas;
    private List<RegistroError> errores = new ArrayList<>();
    private boolean[] elseRelacionados;
    private boolean[] lineasRevisadas;

    //recibe los tokens y el contenido del archivo
    public AnalizadorSintactico(List<Token> tokens, String contenido) {
        this.tokens = tokens;//se asignan los códigos
        this.lineas = contenido.split("\\r\\n|\\n|\\r", -1);//divide el texto en líneas
        this.elseRelacionados = new boolean[tokens.size()];//hace el control de else
        this.lineasRevisadas = new boolean[lineas.length];//hace control de líneas
    }

    //recorre los tokens y busca los comandos que se deben validar
    public List<RegistroError> analizar() {

        errores.clear();//limpian la lista de errores anteriores.

        //se reinician los arreglos del control
        elseRelacionados = new boolean[tokens.size()];
        lineasRevisadas = new boolean[lineas.length];

        int posicionToken = 0;//inicia el recorrido en el primer token

        //se recorren los tokens disponibles
        while (posicionToken < tokens.size()) {
            //se obtiene el lexema del token en el que esta
            String palabra = tokens.get(posicionToken).getLexema();
            //se valida si se trata de un while
            if (palabra.equals("while")) {
                validarWhile(posicionToken);
            //se valida si se trata de un if
            } else if (palabra.equals("if")) {
                validarIf(posicionToken);

            //se valida si se trata de un echo
            } else if (palabra.equals("echo")) {
                validarEcho(posicionToken);
                
            //se revisa si hay un else sin if
            } else if (palabra.equals("else")
                    && !elseRelacionados[posicionToken]) {
                //se guarda el error de else 
                agregarError(430, tokens.get(posicionToken).getLinea(),"El else no pertenece a un bloque if.");
            }
            posicionToken++;//avanza al siguiente token
        }
        return new ArrayList<>(errores);//devuelve la lista de errores encontrados
    }

    
    
    
    //se valida la estructura de while
    private void validarWhile(int posicionInicio) {

        //se obtiene el número de línea del while
        int linea = tokens.get(posicionInicio).getLinea();

        //verifica el paréntesis de apertura
        if (posicionInicio + 1 >= tokens.size()
                || !tokens.get(posicionInicio + 1).getLexema().equals("(")) {
            //se registra la falta del paréntesis inicial
            agregarError(400, linea, "El while debe tener parentesis de apertura.");
            return;
        }

        //busca el paréntesis de cierre
        int posicionCierre = buscarParentesisCierre(posicionInicio + 1);
        //se comprueba si falta el paréntesis final
        if (posicionCierre == -1) {   
            //registra la falta del paréntesis de cierre
            agregarError(401, linea, "El while no tiene parentesis de cierre.");
            return;
        }

        //comprueba que tenga alguna condición
        if (posicionCierre == posicionInicio + 2) {
            //se registra la condición vacía
            agregarError(402, linea,"El while debe tener una condicion.");
        }

        //se calcula la posición de la llave de inicio
        int posicionLlave = posicionCierre + 1;
        //se verifica la llave de apertura
        if (posicionLlave >= tokens.size()
                || !tokens.get(posicionLlave).getLexema().equals("{")) {
            //registra la falta de llave de apertura
            agregarError(403, linea, "El while debe tener una llave de apertura.");
            return;
        }

        //se busca la llave de cierree
        int posicionFin = buscarLlaveCierre(posicionLlave);
        //se verifica si falta la llave final
        if (posicionFin == -1) {         
            //se registra la falta de llave de cierre
            agregarError(404, linea, "El while no tiene llave de cierre.");
            return;
        }

        //se valida el contenido del bloque
        if (!validarContenido(posicionLlave, posicionFin)) {
            //registra la falta de instrucciones válidas
            agregarError(405, linea,"El bloque while debe tener al menos una instrucción válida.");
        }

        //se valida la indentación 
        validarIndentacion(posicionLlave, posicionFin);
    }

    
    
    
    //valida la estructura del If
    private void validarIf(int posicionInicio) {

        //obtiene la línea donde aparece el if
        int linea = tokens.get(posicionInicio).getLinea();

        //comprueba el paréntesis de la apertura
        if (posicionInicio + 1 >= tokens.size()
                || !tokens.get(posicionInicio + 1).getLexema().equals("(")) {
            //se registra la falta del paréntesis inicial
            agregarError(410, linea, "El if debe tener paréntesis de apertura.");
            return;
        }

        //busca el paréntesis de cierre
        int posicionCierre = buscarParentesisCierre(posicionInicio + 1);
        //se comprueba si falta el paréntesis final
        if (posicionCierre == -1) {
            //se registra la falta del paréntesis de cierre
            agregarError(411, linea, "El if no tiene paréntesis de cierre.");
            return;
        }

        //comprueba que tenga una condición
        if (posicionCierre == posicionInicio + 2) {
            //se registra la condición vacía
            agregarError(412, linea,"El if debe tener una condición.");
        }

        //verifica la llave de apertura
        int posicionLlave = posicionCierre + 1;
        if (posicionLlave >= tokens.size()
                || !tokens.get(posicionLlave).getLexema().equals("{")) {
            //se registra la falta de llave de apertura
            agregarError(413, linea,"El if debe tener una llave de apertura.");
            return;
        }

        //se busca la llave de cierre
        int posicionFin = buscarLlaveCierre(posicionLlave);
        //verifica si falta la llave final
        if (posicionFin == -1) {
            //se registra la falta de llave de cierre
            agregarError(414, linea,"El if no tiene llave de cierre.");
            return;
        }
        
       //se debe comprobar que el bloque if tenga instrucciones
       if (posicionFin == posicionLlave + 1|| !validarContenido(posicionLlave, posicionFin)) {
           agregarError(415, linea,"El bloque if debe tener al menos una instrucción válida.");
       }
       
        //se valida la indentación del bloque
        validarIndentacion(posicionLlave, posicionFin);
        
        //valida si continúa un bloque else
        int posicionElse = posicionFin + 1;

        //se valida el else si aparece después del bloque
        if (posicionElse < tokens.size()
                && tokens.get(posicionElse).getLexema().equals("else")) {
            validarElse(posicionElse);
        }
    }

    
    
    
    //valida la estructura del else
    private void validarElse(int posicionInicio) {

        //se obtiene la línea donde aparece el else
        int linea = tokens.get(posicionInicio).getLinea();

        //indica que  else pertenece a un if
        elseRelacionados[posicionInicio] = true;

        //se calcula la posición de la llave inicial
        int posicionLlave = posicionInicio + 1;

        //se comprueba la llave de apertura
        if (posicionLlave >= tokens.size()
                || !tokens.get(posicionLlave).getLexema().equals("{")) {
            //se registra el error
            agregarError(431, linea, "El else debe tener una llave de apertura.");
            return;
        }

        //se busca la llave de cierre
        int posicionFin = buscarLlaveCierre(posicionLlave);
        //se valida si falta la llave final
        if (posicionFin == -1) {
            agregarError(432, linea, "El else no tiene llave de cierre.");
            return;
        }

        //valida que tenga instrucciones correctas
        if (!validarContenido(posicionLlave, posicionFin)) {
            agregarError(433, linea,"El bloque else debe tener al menos una instruccion valida.");
        }

        //se valida la indentación 
        validarIndentacion(posicionLlave, posicionFin);
    }
    
    
    

    //valida la estructura de la sentencia Echo
    private void validarEcho(int posicionInicio) {

        //se obtiene la línea donde aparece echo
        int linea = tokens.get(posicionInicio).getLinea();
        
        //se inicializan las variables de control para la validación
        boolean expresion = false;
        boolean parentesis = false;
        boolean puntoComa = false;

        int posicionActual = posicionInicio + 1;//se inicia la revisión después de echo

        //busca los elementos de echo en la misma linea
        while (posicionActual < tokens.size()
                && tokens.get(posicionActual).getLinea() == linea) {
            //se obtiene el token actual
            Token token = tokens.get(posicionActual);
            String palabra = token.getLexema();//se obtiene el lexema del token

            //indica si se encuentra punto y coma
            if (palabra.equals(";")) {
                puntoComa = true;
                break;
            }

            //indicasi aparecen paréntesis
            if (palabra.equals("(") || palabra.equals(")")) {
                parentesis = true;
            }

            //indica si existe una expresión válida
            if (token.getTipo().equals("IDENTIFICADOR")
                    || token.getTipo().equals("CADENA")
                    || token.getTipo().equals("NUMERO")
                    || token.getTipo().equals("IDENTIFICADOR_DE_PALABRA")) {
                expresion = true;
            }

            posicionActual++;//sigue al siguiente token
        }

        //valida que tenga alguna expresión
        if (!expresion) {
            agregarError(420, linea,"El echo debe contener una expresión o cadena.");
        }

        //valida que no tenga paréntesis
        if (parentesis) {
            agregarError(421, linea, "El echo no debe utilizar paréntesis.");
        }

        //valida que las comillas esten cerradas
        if (!validarComillas(linea,
                tokens.get(posicionInicio).getInicio())) {
            agregarError(422, linea, "El echo tiene una comilla sin cerrar.");
        }

        //valida que termine con punto y coma
        if (!puntoComa) {
            agregarError(423, linea, "El echo debe finalizar con punto y coma.");
        }
    }

    //busca el paréntesis que cierra la condición
    private int buscarParentesisCierre(int posicionInicio) {

        int nivelParentesis = 0;//se inicializa el contador de paréntesis
        int posicionActual = posicionInicio;//se inicia el recorrido desde la posición indicada

        //se recorren los tokens hasta encontrar el cierre
        while (posicionActual < tokens.size()) {
            //se obtien el lexema actual
            String palabra = tokens.get(posicionActual).getLexema();

            //se aumenta el nivel  al abrir paréntesis
            if (palabra.equals("(")) {
                nivelParentesis++;
            }

            //se reduce el nivel al cerrar paréntesis
            if (palabra.equals(")")) {
                nivelParentesis--;

                //se retorna la posición al cerrar el paréntesis principal
                if (nivelParentesis == 0) {
                    return posicionActual;
                }
            }

            //se detiene si aparece una llave antes de cerrar la condición
            if (palabra.equals("{") && nivelParentesis > 0) {
                return -1;
            }

            posicionActual++;//sigue al siguiente token.
        }

        return -1;//retorna -1 si no encuentra el cierre
    }

    //busca la llave que cierra el bloque
    private int buscarLlaveCierre(int posicionInicio) {

        int nivelLlaves = 0;//se inicializa el contador de llaves
        int posicionActual = posicionInicio;//inicia el recorrido desde la llave de apertura

        //se recorren los tokens hasta encontrar el cierre del bloque
        while (posicionActual < tokens.size()) {

            //se obtiene el lexema actual
            String palabra = tokens.get(posicionActual).getLexema();

            //se aumenta el nivel al abrir llave
            if (palabra.equals("{")) {
                nivelLlaves++;
            }

            //se reduce el nivel al cerrar llave
            if (palabra.equals("}")) {
                nivelLlaves--;

                //se retorna la posición al cerrar el bloque 
                if (nivelLlaves == 0) {
                    return posicionActual;
                }
            }

            posicionActual++;//sigue al siguiente nivel
        }
        return -1;//retorna -1 si no se encuentra la llave del cierre
    }

    //valida que el bloque tenga alguna instrucción válida
    private boolean validarContenido(int posicionInicio, int posicionFin) {

        //se inicia después de la llave de apertura
        int posicionActual = posicionInicio + 1;
        //se revisan los tokens dentro del bloque
        while (posicionActual < posicionFin) {
            //obtiene el lexema y la línea del token actual
            String palabra = tokens.get(posicionActual).getLexema();
            int linea = tokens.get(posicionActual).getLinea();

            //valida si existe un echo correcto
            if (palabra.equals("echo")) {

                //se confirma si el echo cumple
                if (echoValido(posicionActual)) {
                    return true;
                }

                //pasa a la siguiente línea si el echo tiene errores
                while (posicionActual < posicionFin
                        && tokens.get(posicionActual).getLinea() == linea) {
                    posicionActual++;
                }
                continue;
            }

            //valida si existe una asignación correcta
            if (tokens.get(posicionActual).getTipo().equals("IDENTIFICADOR")
                    && asignacionValida(posicionActual, posicionFin)) {
                return true;
            }

            posicionActual++;//sigue al siguiente token
        }
        return false;//retorna dlaso si no hay instrucciones válida
    }

    //valida si el echo cumple con sus reglas
    private boolean echoValido(int posicionInicio) {

        //se obtiene la línea de la sentencia echo
        int linea = tokens.get(posicionInicio).getLinea();

        //se inicializan las variables de control
        boolean expresion = false;
        boolean parentesis = false;
        boolean puntoComa = false;

        int posicionActual = posicionInicio + 1;//inicia después del token echo.

        //revisan los tokens de echo en la misma línea
        while (posicionActual < tokens.size()
                && tokens.get(posicionActual).getLinea() == linea) {

            //obtiene el token y su lexema
            Token token = tokens.get(posicionActual);
            String palabra = token.getLexema();

            //detecta el cierre con punto y coma
            if (palabra.equals(";")) {
                puntoComa = true;
                break;
            }

            //detecta si se usan paréntesis
            if (palabra.equals("(") || palabra.equals(")")) {
                parentesis = true;
            }

            //detecta si hay  expresión válida
            if (token.getTipo().equals("IDENTIFICADOR")
                    || token.getTipo().equals("CADENA")
                    || token.getTipo().equals("NUMERO")
                    || token.getTipo().equals("IDENTIFICADOR_DE_PALABRA")) {
                expresion = true;
            }

            posicionActual++;//sigue al siguiente token
        }

        //verifica que cumpla todas las condiciones
        return expresion && !parentesis && puntoComa
                && validarComillas(linea,
                        tokens.get(posicionInicio).getInicio());
    }

    //valida si existe una asignación valida
    private boolean asignacionValida(int posicionInicio, int posicionFin) {

        //se obtiene la línea de la asignación
        int linea = tokens.get(posicionInicio).getLinea();
        //se inicializan las variables de control de la asignación
        boolean igual = false;
        boolean valor = false;
        boolean puntoComa = false;

        //recorren los tokens de la línea 
        while (posicionInicio < posicionFin
                && tokens.get(posicionInicio).getLinea() == linea) {

            //se obtiene el token y el lexema
            Token token = tokens.get(posicionInicio);
            String palabra = token.getLexema();

            //indica si aparece el operador de asignación
            if (palabra.equals("=")) {
                igual = true;

            //el cierre con punto y coma
            } else if (palabra.equals(";")) {
                puntoComa = true;
                break;

            //valida si hay un valor asignado después del igual
            } else if (igual
                    && (token.getTipo().equals("IDENTIFICADOR")
                    || token.getTipo().equals("CADENA")
                    || token.getTipo().equals("NUMERO")
                    || token.getTipo().equals("IDENTIFICADOR_DE_PALABRA"))) {

                valor = true;
            }
            
            posicionInicio++;//sigue al siguiente token
        }
        
        return igual && valor && puntoComa;//revisa que este completo la asignación
    }

    
    
    
    //valida la indentación 
    private void validarIndentacion(int posicionInicio, int posicionFin) {

        //obtienen las líneas inicial y la final del bloque
        int lineaInicio = tokens.get(posicionInicio).getLinea();
        int lineaFin = tokens.get(posicionFin).getLinea();
 
        //calculan los espacios  y el nivel inicial
        int espaciosBase = contarEspacios(lineas[lineaInicio - 1]);
        int nivel = 1;

        int numeroLinea = lineaInicio + 1;//inicia la revisión desde la línea siguiente al bloque

        //recorren las líneas del bloque
        while (numeroLinea <= lineaFin) {

            //se guarda el primer token encontrado en la línea
            Token primerToken = null;

            //busca el primer token de la línea
            int posicionActual = posicionInicio + 1;

            //se recorre para ubicar el token
            while (posicionActual <= posicionFin) {
                //guarda el primer token que coincida con la línea
                if (tokens.get(posicionActual).getLinea() == numeroLinea) {
                    primerToken = tokens.get(posicionActual);
                    break;
                }
                posicionActual++;//sigue con el siguiente token
            }

            //se obtiene el texto completo de la línea
            String texto = lineas[numeroLinea - 1];

            //revisa la línea si aún no fue verificada
            if (!lineasRevisadas[numeroLinea - 1]) {

                //valida que no hayan tabulaciones
                if (tieneTabulacion(texto)) {
                    agregarError(440, numeroLinea, "No se permiten tabulaciones en la indentación.");
                    
                //revisa la cantidad de espacios si hay tokens
                } else if (primerToken != null) {
                    //se ajusta el nivel esperadi si la línea cierra llave
                    int nivelEsperado = nivel;
                    if (primerToken.getLexema().equals("}")) {
                        nivelEsperado--;
                    }

                    //calculan los espacios esperados según el nivel
                    int espaciosEsperados = espaciosBase + nivelEsperado * 4;

                    //valida que se utilicen 4 espacios
                    if (contarEspacios(texto) != espaciosEsperados) {
                        agregarError(441, numeroLinea, "Se deben utilizar cuatro espacios por nivel.");
                    }
                }
                lineasRevisadas[numeroLinea - 1] = true;//marcan la línea como revisada
            }

            //se cuentan las llaves abiertas y cerradas en la línea
            int llavesAbiertas = 0;
            int llavesCerradas = 0;

            //se cuentan las llaves abiertas y cerradas en la línea en la que esta
            for (int posicion = posicionInicio + 1;
                    posicion <= posicionFin; posicion++) {

                //revisan solo los tokens de la línea en la que esta
                if (tokens.get(posicion).getLinea() == numeroLinea) {

                    String palabra = tokens.get(posicion).getLexema();

                    //se obtiene el lexema del token
                    if (palabra.equals("{")) {
                        llavesAbiertas++;
                    }

                    //suma si se cierra llave
                    if (palabra.equals("}")) {
                        llavesCerradas++;
                    }
                }
            }
            //actualiza el nivel
            nivel = nivel + llavesAbiertas - llavesCerradas;
            numeroLinea++;// sigue a la siguiente línea
        }
    }

    //se cuentan los espacios al inicio de la línea
    private int contarEspacios(String texto) {

        int cantidad = 0;//inicia el contador de espacios

        //se cuentan los espacios consecutivos al inicio
        while (cantidad < texto.length()
                && texto.charAt(cantidad) == ' ') {
            cantidad++;
        }
        return cantidad;//retorna la cantidad de espacios
    }

    //valida si hay tabulaciones al inicio de una línea
    private boolean tieneTabulacion(String texto) {

        int posicion = 0;//inicia en el primer carácter de la línea

        //se revisan los caracteres iniciales de la línea
        while (posicion < texto.length()) {

            char caracter = texto.charAt(posicion);//se obtiene el carácter en el que esta

            //se retorna true si se encuentra una tabulación
            if (caracter == '\t') {
                return true;
            }

            //se detiene al encontrar un carácter distinto de espacio
            if (caracter != ' ') {
                break;
            }
            
            posicion++;//sigue al siguiente nivel.
        }
        return false;//retorna falso si no hay tabulaciones 
    }

    //valida que las comillas esten cerradas
    private boolean validarComillas(int numeroLinea, int posicionInicio) {

        //se obtiene el texto de la línea indicada
        String texto = lineas[numeroLinea - 1];

        char comillaAbierta = 0;//controla si hay una comilla abierta
        int posicion = posicionInicio;//inicia desde la posición indicada

        //se recorren los caracteres de la línea
        while (posicion < texto.length()) {
            char caracter = texto.charAt(posicion);//se obtiene el carácter actual
            //ignora caracteres escapados
            if (caracter == '\\') {
                posicion = posicion + 2;
                continue;
            }

            //se ignoran los comentarios con signo numeral
            if (comillaAbierta == 0 && caracter == '#') {
                break;
            }
            //se ignoran los comentarios con doble barra
            if (comillaAbierta == 0 && caracter == '/'
                    && posicion + 1 < texto.length()
                    && texto.charAt(posicion + 1) == '/') {
                break;
            }

            //valida a las comillas simples y las dobles
            if (caracter == '"' || caracter == '\'') {
                //abre la comilla si no había alguns activa
                if (comillaAbierta == 0) {
                    comillaAbierta = caracter;
                //se cierra la comilla si coincide con la abierta
                } else if (comillaAbierta == caracter) {
                    comillaAbierta = 0;
                }
            }

            //se detiene cuando encuentra punto y coma afuera de las comillas
            if (caracter == ';' && comillaAbierta == 0) {
                break;
            }

            posicion++;//sigue al siguiente carácter
        }

        return comillaAbierta == 0;//retorna true si no hay comillas abiertas
    }

    
    
    
    //se guardan todos los errores encontrados
    private void agregarError(int codigo, int linea, String descripcion) {
        //se agrega el error a la lista
        errores.add(new RegistroError(codigo, linea, descripcion));
    }
} 