package cemestre.orden;

import cemestre.dominio.Resultado;

import java.util.Comparator;

/** Estrategia: hora promedio de inicio de menor a mayor; desempata por ID ascendente. */
public final class OrdenPorHoraPromedio implements EstrategiaOrdenCombinacion {

    @Override
    public String nombre() {
        return "Hora promedio de inicio (menor a mayor)";
    }

    @Override
    public Comparator<Resultado> comparador() {
        return Comparator
                .comparingDouble(UtilHorario::horaPromedioDeInicio)
                .thenComparingInt(Resultado::getId);
    }
}
