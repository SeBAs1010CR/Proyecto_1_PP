package cemestre.orden;

import cemestre.dominio.Resultado;

import java.util.Comparator;

/**
 * Criterio definido por el grupo (propuesta, pendiente de confirmar por el equipo):
 * más créditos primero; desempata por ID ascendente.
 */
public final class OrdenPorCreditos implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        return "Créditos (mayor a menor)";
    }

    @Override
    public Comparator<Resultado> comparador() {
        return Comparator
                .comparingInt(Resultado::getCreditos).reversed()
                .thenComparingInt(Resultado::getId);
    }
}
