package cemestre.orden; // Paquete dedicado a las estrategias de ordenamiento

import cemestre.dominio.Resultado; // Modelo de datos sobre el que se aplica el orden
import java.util.Comparator; // Contrato estándar de Java para comparar dos elementos
import java.util.List; // Tipo de colección devuelto al ordenar resultados
import java.util.Objects; // Utilidad para validar argumentos no nulos

/**
 * Contrato del patrón Strategy para ordenar listas de {@link Resultado}.
 * Permite cambiar el criterio de ordenamiento en tiempo de ejecución sin modificar
 * la interfaz gráfica ni la lógica de carga de datos.
 */
public interface EstrategiaOrdenCombinacion {

    /**
     * Nombre legible del criterio para mostrar en controles de selección (ej. JComboBox en Swing).
     *
     * @return etiqueta descriptiva de la estrategia.
     */
    String nombre();

    /**
     * Define cómo comparar dos combinaciones según esta estrategia.
     *
     * @return comparador no nulo para {@link Resultado}.
     */
    Comparator<Resultado> comparador();

    /**
     * Ordena una lista de resultados aplicando {@link #comparador()} sin mutar la lista original.
     *
     * @param resultados lista de entrada (no nula).
     * @return nueva lista ordenada según la estrategia.
     */
    default List<Resultado> ordenar(List<Resultado> resultados) {
        // Valida que la lista de entrada no sea nula para fallar de forma explícita y temprana
        Objects.requireNonNull(resultados, "La lista de resultados no puede ser nula");
        // Crea un stream, aplica el comparador de la estrategia y recolecta una lista inmutable
        return resultados.stream()
                .sorted(comparador())
                .toList();
    }
}