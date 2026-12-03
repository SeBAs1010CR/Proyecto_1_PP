package cemestre.orden;

import cemestre.dominio.Resultado;

import java.util.Comparator;

/** Estrategia: menos días con clases primero; desempata por ID ascendente. */
public final class OrdenPorDiasTEC implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        return "Menos días en el TEC";
    }

    @Override
    public Comparator<Resultado> comparador() {
        return Comparator
                .comparingInt(UtilHorario::diasDistintos)
                .thenComparingInt(Resultado::getId);
    }
}
