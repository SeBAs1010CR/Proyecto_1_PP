package cemestre.gui;

import java.util.List;

/**
 * Curso-grupo de una combinación, con lo mínimo que la interfaz
 * debe mostrar en el horario: código, nombre y número de grupo.
 */
public record CursoVista(String codigo, String nombre, int grupo,
                         int creditos, List<BloqueVista> bloques) {

    /** Etiqueta corta del par curso-grupo, ej.: "CE1101-G3". */
    public String etiqueta() {
        return codigo + "-G" + grupo;
    }
}
