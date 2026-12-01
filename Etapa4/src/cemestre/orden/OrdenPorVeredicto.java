package cemestre.orden; // Mismo paquete que la interfaz EstrategiaOrdenCombinacion

import cemestre.dominio.ResultadoCombinacion; // Entidad a ordenar
import java.util.Comparator; // Construcción composable de comparadores

/**
 * Estrategia concreta: coloca primero las combinaciones con veredicto "cumple"
 * y desempata por identificador de combinación ascendente.
 */
public final class OrdenPorVeredicto implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        // Texto amigable para mostrar en la interfaz gráfica
        return "Veredicto (cumple primero)";
    }

    @Override
    public Comparator<ResultadoCombinacion> comparador() {
        // comparing(cumple) ordena false antes que true; reversed() pone true primero
        // thenComparingInt asegura un orden estable cuando dos filas tienen el mismo veredicto
        return Comparator
                .comparing(ResultadoCombinacion::cumple).reversed()
                .thenComparingInt(ResultadoCombinacion::idCombinacion);
    }
}