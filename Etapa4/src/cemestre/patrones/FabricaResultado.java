package cemestre.patrones;

import cemestre.dominio.CombinacionRechazada;
import cemestre.dominio.CombinacionValida;
import cemestre.dominio.Grupo;
import cemestre.dominio.Resultado;

import java.util.List;

/**
 * Factory: crea la subclase de Resultado que corresponde al veredicto.
 * "cumple" -> CombinacionValida; "no_cumple" -> CombinacionRechazada.
 */
public final class FabricaResultado {

    private FabricaResultado() {
    }

    public static Resultado crear(int id, List<Grupo> grupos, String veredicto, String razon) {
        if ("cumple".equals(veredicto)) {
            return new CombinacionValida(id, grupos);
        }
        if ("no_cumple".equals(veredicto)) {
            return new CombinacionRechazada(id, grupos, razon);
        }
        throw new IllegalArgumentException("Veredicto desconocido: " + veredicto);
    }
}
