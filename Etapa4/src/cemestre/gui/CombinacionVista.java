package cemestre.gui;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Combinación evaluada por la etapa 3, lista para mostrarse:
 * sus cursos, el veredicto (cumple o no) y la razón de rechazo.
 */
public record CombinacionVista(String id, List<CursoVista> cursos,
                               boolean cumple, String razon) {

    public int creditosTotales() {
        return cursos.stream().mapToInt(CursoVista::creditos).sum();
    }

    /** Resumen de los pares curso-grupo, ej.: "CE1101-G3 | MA1403-G6". */
    public String resumenCursos() {
        return cursos.stream()
                     .map(CursoVista::etiqueta)
                     .collect(Collectors.joining(" | "));
    }

    public String veredictoTexto() {
        return cumple ? "Cumple" : "No cumple";
    }
}
