package cemestre.orden; // Paquete de estrategias de ordenamiento

import cemestre.dominio.ResultadoCombinacion; // Entidad a ordenar
import java.util.Comparator; // Comparador encadenado

/**
 * Estrategia concreta: ordena de mayor a menor según la cantidad de cursos
 * de cada combinación, desempatando por ID ascendente.
 */
public final class OrdenPorCantidadCursos implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        // Descripción para controles de interfaz
        return "Cantidad de cursos (mayor a menor)";
    }

    @Override
    public Comparator<ResultadoCombinacion> comparador() {
        // comparingInt sobre cantidadCursos() ordena ascendente; reversed() invierte a descendente
        // thenComparingInt mantiene un desempate predecible ante empates en cantidad de cursos
        return Comparator
                .comparingInt(ResultadoCombinacion::cantidadCursos).reversed()
                .thenComparingInt(ResultadoCombinacion::idCombinacion);
    }
}