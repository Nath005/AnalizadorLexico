package analizador;

/**
 * Proyecto: Analizador Léxico en Java (PHP)
 * Autor: Nathalie Enríquez 
 * Año: 2026
 */

//variables que guardan los datos de cada token
public class Token {
    private final String tipo;
    private final String lexema;
    private final int linea;
    private final int inicio;

    //contructor que recibe los valores para hacer el token
    public Token(String tipo, String lexema, int linea, int inicio) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.linea = linea;
        this.inicio = inicio;
    }

    //retorna el tipo de token 
    public String getTipo() { 
        return tipo; 
    }
    //retorna el texto que encontró el analizador
    public String getLexema() { 
        return lexema; 
    }
    //retorna el número de línea donde esta el token
    public int getLinea() { 
        return linea; 
    }
    //retorna la posición donde inicia el token en la línea
    public int getInicio() { 
        return inicio; 
    }
    
}
