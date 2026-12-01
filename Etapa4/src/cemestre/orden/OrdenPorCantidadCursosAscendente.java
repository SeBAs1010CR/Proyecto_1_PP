package cemestre.orden; // Paquete de estrategias de ordenamiento

import cemestre.dominio.ResultadoCombinacion; // Entidad a ordenar
import java.util.Comparator; // Comparador de enteros

/**
 * Estrategia concreta: ordena de menor a mayor según la cantidad de cursos
 * de cada combinación, desempatando por ID ascendente.
 */
public final class OrdenPorCantidadCursosAscendente implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        // Etiqueta descriptiva para selector de orden en la interfaz
        return "Cantidad de cursos (menor a mayor)";
    }

    @Override
    public Comparator<ResultadoCombinacion> comparador() {
        // comparingInt ordena ascendente por cantidad de cursos y luego desempata por idCombinacion
        return Comparator
                .comparingInt(ResultadoCombinacion::cantidadCursos)
                .thenComparingInt(ResultadoCombinacion::idCombinacion);
    }
}