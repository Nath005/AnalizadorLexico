# AnalizadorLexico

Analizador léxico, sintáctico y semántico en Java para archivos PHP.

### Función:
- **Léxico:** identifica variables, palabras y números.
- **Sintáctico:** revisa estructuras como `if`, `else`, `while` y `echo`.
- **Semántico:** valida que las variables se asignen antes de usarse.
- Genera un registro `<archivo>-errores.log` junto a los `.php` analizados.

### Ejecución:
**Requisito:** Apache NetBeans IDE 24 o superior (el proyecto se probó en NetBeans 31).

### Desde CMD:
1. Compilá el proyecto en NetBeans para generar `dist/AnalizadorLexico.jar`.
2. Poné los `.php` a analizar (por ejemplo, `prueba.php`) dentro de `dist/`.
3. Abrí `cmd` en la barra de direcciones de `dist/` y ejecutá `java -jar AnalizadorLexico.jar`.

   

<img width="1101" height="356" alt="Captura de pantalla (1275)" src="https://github.com/user-attachments/assets/32ab2742-036e-48ca-bf99-d8f8b741d56d" />
