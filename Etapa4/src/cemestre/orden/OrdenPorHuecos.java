package cemestre.orden;

import cemestre.dominio.Resultado;

import java.util.Comparator;

/** Estrategia: menos minutos libres entre clases primero; desempata por ID ascendente. */
public final class OrdenPorHuecos implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        return "Menos huecos";
    }

    @Override
    public Comparator<Resultado> comparador() {
        return Comparator
                .comparingInt(UtilHorario::minutosDeHuecos)
                .thenComparingInt(Resultado::getId);
    }
}
