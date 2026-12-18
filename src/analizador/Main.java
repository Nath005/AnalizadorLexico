package analizador;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

/**
 * Proyecto: Analizador Léxico en Java (PHP)
 * Autor: Nathalie Enríquez 
 * Año: 2026
 */


public class Main {
    
    //es el método que se ejecuata al iniciar el programa
    public static void main(String[] args) {
      
        try { //obtiene la ruta de la carpeta donde se esta corriendo el programa
            Path carpeta = Path.of("").toAbsolutePath();
            //busca todos los archivos dentro de la carpeta y filtra los .php
            List<Path> archivos = Files.list(carpeta)
                    .filter(Files::isRegularFile)
                    .filter(ruta -> ruta.getFileName().toString().endsWith(".php"))
                    .sorted()
                    .toList();

            //valida si la lista esta vacia y avisa al usuario por medio de la consola
            if (archivos.isEmpty()) {
                System.out.println("No se encontró ningún archivo con extensión .php en:");
                System.out.println(carpeta);
                return;
            }

            //recorre los archivos .php encontrado para luego analizarlo
            for (Path archivo : archivos) {
                analizarArchivo(archivo);
            }
            
        } catch (IOException ex) {
            System.out.println("No se pudo leer la carpeta de ejecución: " + ex.getMessage());
        }
    }

    //método para leer el contenido del archivo .php, ejecutar el analizador y guardar el log con los errores 
    private static void analizarArchivo(Path archivo) {
        try {
            //lee el texto del archivo usando los codificadores UTF-8
            String contenido = Files.readString(archivo, StandardCharsets.UTF_8);
            
            //es la instancia del analizador lexico
            AnalizadorLexico analizador = new AnalizadorLexico();    
            //ejecuta el análisis y obtiene la lista de errores ya encontrados
            List<RegistroError> errores = analizador.analizar(contenido);
            
            
            
            //se ejecuta el análisis sintácticos
            AnalizadorSintactico sintactico = new AnalizadorSintactico(
                    analizador.getTokens(), contenido);       
            //se obtienen los errores encontrados
            List<RegistroError> erroresSintacticos = sintactico.analizar();           
            //agrega los errores sintácticos a la lista
            errores.addAll(erroresSintacticos);
 
            
            //ejecuta el analisis semántico
            AnalizadorSemantico semantico = new AnalizadorSemantico(
                    analizador.getTokens());
            //se obtienen los errores encontrados
            List<RegistroError> erroresSemanticos = semantico.analizar();
            //se agregan los errores semánticos a la lista
            errores.addAll(erroresSemanticos);
            
            
            
            //prepara el nombre del archivo de salida y le pone la extensión por -errores.log
            String nombreLog = archivo.getFileName().toString();
            nombreLog = nombreLog.substring(0, nombreLog.length() - 4) + "-errores.log";
            //va a definir la ruta donde se guarda el archivode registro en la carpeta
            Path salida = archivo.resolveSibling(nombreLog);
            //escribe el informe generado por el analizador en el archivo log
            Files.writeString(salida, analizador.crearInforme(contenido, errores), StandardCharsets.UTF_8);
            //muestra por consola el resultado del proceso para cada archivo
            System.out.println("Archivo analizado: " + archivo.getFileName());
            System.out.println("Registro generado: " + salida.getFileName());
            System.out.println("Errores encontrados: " + errores.size());
        } catch (IOException ex) {
            System.out.println("No se logró analizar " + archivo.getFileName() + ": " + ex.getMessage());
        }
    }
}
