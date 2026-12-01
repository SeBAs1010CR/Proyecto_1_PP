package cemestre.dominio; // Declara el paquete al que pertenece este tipo dentro de src/

import java.util.Arrays; // Importa Arrays para procesar cadenas de cursos separadas por delimitadores

/**
 * Representa una combinación evaluada exportada por la Etapa 3 (Prolog).
 * Al ser un {@code record}, es inmutable por defecto y genera automáticamente
 * constructor canónico, getters, {@code equals}, {@code hashCode} y {@code toString}.
 */
public record ResultadoCombinacion(
        int idCombinacion, // Identificador numérico de la combinación en la salida de Prolog
        String cursosRaw, // Cadena con los cursos/grupos de la combinación (ej. "MA1403-G6,CE1101-G3")
        String veredicto, // Estado de evaluación (ej. "cumple" o "rechaza")
        String razon // Motivo del veredicto (ej. "Ninguna" o detalle de restricción)
) {

    /**
     * Constructor compacto: normaliza campos nulos o con espacios extra al instanciar el record.
     */
    public ResultadoCombinacion {
        // Si cursosRaw viene nulo, se normaliza a cadena vacía para evitar NullPointerException
        cursosRaw = (cursosRaw == null) ? "" : cursosRaw.trim();
        // Si veredicto viene nulo, se normaliza a cadena vacía para comparaciones seguras
        veredicto = (veredicto == null) ? "" : veredicto.trim();
        // Si razon viene nula, se normaliza a cadena vacía para mantener consistencia en UI/CSV
        razon = (razon == null) ? "" : razon.trim();
    }

    /**
     * Indica si la combinación cumple con todas las políticas evaluadas en Prolog.
     *
     * @return {@code true} si el veredicto equivale a "cumple" (sin importar mayúsculas/minúsculas).
     */
    public boolean cumple() {
        // Compara ignorando mayúsculas/minúsculas contra el valor esperado "cumple"
        return "cumple".equalsIgnoreCase(veredicto);
    }

    /**
     * Calcula la cantidad de cursos presentes en {@code cursosRaw}.
     * Soporta separadores por coma (',') o barra vertical ('|').
     *
     * @return número de cursos válidos detectados; 0 si la cadena está vacía.
     */
    public int cantidadCursos() {
        // Si no hay cursos registrados, retorna 0 de inmediato
        if (cursosRaw.isBlank()) {
            return 0;
        }
        // Divide por ',' o '|', recorta espacios, descarta entradas vacías y cuenta los elementos
        return (int) Arrays.stream(cursosRaw.split("[,|]"))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .count();
    }
}