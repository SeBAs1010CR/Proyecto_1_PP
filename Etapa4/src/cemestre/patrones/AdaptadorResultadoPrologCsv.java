package cemestre.patrones;

import cemestre.dominio.Grupo;
import cemestre.dominio.Resultado;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Adapter: convierte una línea de output/resultados_etapa3.csv (salida de Prolog)
 * en un Resultado. Formato: id;cursos;veredicto;razon
 * donde cursos = "CE1101-G3|MA1403-G3".
 */
public final class AdaptadorResultadoPrologCsv {

    /**
     * @param grupos mapa "CODIGO-Gn" -> Grupo, construido desde el catálogo de C.
     */
    public Resultado adaptar(String linea, Map<String, Grupo> grupos) {
        String[] c = linea.split(";", 4);
        if (c.length != 4) {
            throw new IllegalArgumentException("Línea de resultado incompleta: " + linea);
        }
        int id = Integer.parseInt(c[0].trim());
        List<Grupo> combinacion = new ArrayList<>();
        for (String clave : c[1].trim().split("\\|")) {
            Grupo grupo = grupos.get(clave.trim());
            if (grupo == null) {
                throw new IllegalArgumentException(
                        "El grupo " + clave + " de la combinación " + id
                                + " no existe en el catálogo");
            }
            combinacion.add(grupo);
        }
        return FabricaResultado.crear(id, combinacion, c[2].trim(), c[3].trim());
    }
}
