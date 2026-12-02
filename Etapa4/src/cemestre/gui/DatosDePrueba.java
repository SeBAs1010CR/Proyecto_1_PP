package cemestre.gui;

import java.util.Comparator;
import java.util.List;

/**
 * Combinaciones de ejemplo para probar la interfaz mientras se conecta
 * la carga real de la salida de Prolog. Los criterios de orden definidos
 * aquí son provisionales: se sustituyen por las estrategias del paquete
 * de ordenamiento cuando estén integradas.
 */
public final class DatosDePrueba {

    private DatosDePrueba() { }

    public static List<CombinacionVista> combinaciones() {
        CursoVista ce1101 = new CursoVista("CE1101",
            "Introducción a la programación", 3, 3,
            List.of(new BloqueVista("MIE", 730, 920),
                    new BloqueVista("VIE", 730, 920)));

        CursoVista ce1103 = new CursoVista("CE1103",
            "Algoritmos y estructuras de datos I", 2, 4,
            List.of(new BloqueVista("MAR", 930, 1120),
                    new BloqueVista("JUE", 930, 1120)));

        CursoVista ma1403 = new CursoVista("MA1403",
            "Matemática discreta", 6, 4,
            List.of(new BloqueVista("LUN", 1300, 1450),
                    new BloqueVista("MIE", 1300, 1450)));

        CursoVista em5001 = new CursoVista("EM5001",
            "Matemática para la enseñanza", 1, 4,
            List.of(new BloqueVista("SAB", 800, 1150)));

        CursoVista fi1101 = new CursoVista("FI1101",
            "Física general I", 4, 3,
            List.of(new BloqueVista("MAR", 1300, 1550)));

        return List.of(
            new CombinacionVista("c1", List.of(ce1101, ce1103, ma1403),
                true, "Ninguna"),
            new CombinacionVista("c2", List.of(ce1101, ce1103, em5001),
                true, "Ninguna"),
            new CombinacionVista("c3", List.of(ce1101, ce1103),
                false, "Violacion de regla de incompatibilidad"),
            new CombinacionVista("c4", List.of(ce1101, ma1403, fi1101),
                false, "Exceso de cursos permitidos por area"),
            new CombinacionVista("c5", List.of(ce1101, ce1103, ma1403, fi1101),
                false, "Incumplimiento de balance de carreras"));
    }

    public static List<OpcionOrden> ordenes() {
        return List.of(
            new OpcionOrden("Créditos (mayor a menor)",
                Comparator.comparingInt(CombinacionVista::creditosTotales)
                          .reversed()),
            new OpcionOrden("Cantidad de cursos",
                Comparator.comparingInt(c -> c.cursos().size())),
            new OpcionOrden("Cumplen primero",
                Comparator.comparing(CombinacionVista::cumple).reversed()));
    }
}
