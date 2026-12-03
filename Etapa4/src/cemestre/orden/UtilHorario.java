package cemestre.orden;

import cemestre.dominio.Grupo;
import cemestre.dominio.Horario;
import cemestre.dominio.Resultado;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * Cálculos sobre los bloques horarios de una combinación, compartidos por las
 * estrategias de orden que miden el horario (días, huecos, hora de inicio).
 */
final class UtilHorario {

    private UtilHorario() {
    }

    /** "07:30" -> 450 minutos desde medianoche. */
    static int minutos(String hora) {
        String[] partes = hora.split(":");
        return Integer.parseInt(partes[0].trim()) * 60 + Integer.parseInt(partes[1].trim());
    }

    /** Todos los bloques de la combinación, de todos sus grupos. */
    static List<Horario> bloques(Resultado resultado) {
        List<Horario> bloques = new ArrayList<>();
        for (Grupo grupo : resultado.getGrupos()) {
            bloques.addAll(grupo.getHorarios());
        }
        return bloques;
    }

    /** Cantidad de días distintos con clases. */
    static int diasDistintos(Resultado resultado) {
        return (int) bloques(resultado).stream().map(Horario::getDia).distinct().count();
    }

    /** Suma, en minutos, del tiempo libre entre bloques consecutivos de cada día. */
    static int minutosDeHuecos(Resultado resultado) {
        Map<String, List<int[]>> porDia = new TreeMap<>();
        for (Horario horario : bloques(resultado)) {
            porDia.computeIfAbsent(horario.getDia(), d -> new ArrayList<>())
                  .add(new int[] {minutos(horario.getInicio()), minutos(horario.getFin())});
        }
        int huecos = 0;
        for (List<int[]> intervalos : porDia.values()) {
            intervalos.sort((a, b) -> Integer.compare(a[0], b[0]));
            for (int i = 1; i < intervalos.size(); i++) {
                int hueco = intervalos.get(i)[0] - intervalos.get(i - 1)[1];
                if (hueco > 0) {
                    huecos += hueco;
                }
            }
        }
        return huecos;
    }

    /** Promedio, en minutos, de la hora de inicio de todos los bloques. */
    static double horaPromedioDeInicio(Resultado resultado) {
        return bloques(resultado).stream()
                .mapToInt(h -> minutos(h.getInicio()))
                .average()
                .orElse(0);
    }
}
