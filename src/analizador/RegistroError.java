package analizador;

/**
 * Proyecto: Analizador Léxico en Java (PHP)
 * Autor: Nathalie Enríquez 
 * Año: 2026
 */

//variables para poder guardar la información del error al revisar el archivo
public class RegistroError {
   private final int codigo;
    private final int linea;
    private final String descripcion;

    //constructor que inicializa los datos del error con el código, línea y descripción
    public RegistroError(int codigo, int linea, String descripcion) {
        this.codigo = codigo;
        this.linea = linea;
        this.descripcion = descripcion;
    }

    //formato del texto para que se muestre ordenado en el archivo de log
    public String comoTexto() {
        return String.format("Error %03d. Línea %04d. %s", codigo, linea, descripcion);
    }
}
