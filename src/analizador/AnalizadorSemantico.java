package analizador;

import java.util.ArrayList;
import java.util.List;

/**
 * Proyecto: Analizador Léxico en Java (PHP)
 * Autor: Nathalie Enríquez 
 * Año: 2026
 */

public class AnalizadorSemantico {

    //listas para guardar los tokens, los errores y variables asignadas
    private List<Token> tokens;
    private List<RegistroError> errores = new ArrayList<>();
    private List<String> variablesAsignadas = new ArrayList<>();

    
    //se reciben los tokens del analizador léxico
    public AnalizadorSemantico(List<Token> tokens) {
        this.tokens = tokens;
    }

    
    //comienza el análisis semántico
    public List<RegistroError> analizar() {

        //se limpian las listas antes de iniciar un nuevo análisis
        errores.clear();
        variablesAsignadas.clear();

        int posicionToken = 0;//se inicializa para poder recorrer los tokens desde el inicio

        //se recorren los tokens para poder revisar las variables
        while (posicionToken < tokens.size()) {

            Token token = tokens.get(posicionToken);//se obtiene el token en la posición que esta

            //se verifica si el token corresponde a un identificador
            if (token.getTipo().equals("IDENTIFICADOR")) {

                String variable = token.getLexema();//se obtiene el nombre de la variable desde el lexema

                //comprueba si la variable recibe un valor
                if (esAsignacion(posicionToken)) {

                    //se agrega la variable si aún no ha sido asignada
                    if (!variablesAsignadas.contains(variable)) {
                        variablesAsignadas.add(variable);
                    }

                } else {

                    //comprueba si la variable ya fue asignada
                    if (!variablesAsignadas.contains(variable)) {

                        //se registra el error si la variable se usa sin asignación antes
                        agregarError(501, token.getLinea(),
                                "La variable " + variable + " se utiliza antes de recibir un valor.");
                    }
                }
            }
            posicionToken++;//se avanza al siguiente token
        }
        return new ArrayList<>(errores);//se retorna una copia de la lista de errores ya encontrados
    }

    
    
    //se valida si existe una asignación
    private boolean esAsignacion(int posicion) {

        //se valida que exista un token siguiente dentro del rango de la lista
        if (posicion + 1 < tokens.size()
                && tokens.get(posicion + 1).getLexema().equals("=")) {

            return true;//si es true indica que corresponde a una asignación
        }
        return false;//si no indica que no es una asignación
    }

    
    
    //guarda los errores que fueron encontrados
    private void agregarError(int codigo, int linea, String descripcion) {

        //se hace el registro del error y se añade a la lista
        errores.add(new RegistroError(codigo, linea, descripcion));
    }
}