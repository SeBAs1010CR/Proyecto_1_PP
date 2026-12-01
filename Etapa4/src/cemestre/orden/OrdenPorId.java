package cemestre.orden; // Paquete de estrategias de ordenamiento

import cemestre.dominio.ResultadoCombinacion; // Entidad a ordenar
import java.util.Comparator; // Comparador de enteros primitivos

/**
 * Estrategia concreta: ordena las combinaciones de forma ascendente según su ID.
 */
public final class OrdenPorId implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        // Etiqueta descriptiva del criterio
        return "ID de combinación (ascendente)";
    }

    @Override
    public Comparator<ResultadoCombinacion> comparador() {
        // Compara directamente el campo idCombinacion de menor a mayor
        return Comparator.comparingInt(ResultadoCombinacion::idCombinacion);
    }
}