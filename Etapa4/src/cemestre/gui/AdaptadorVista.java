package cemestre.gui;

import cemestre.dominio.Grupo;
import cemestre.dominio.Horario;
import cemestre.dominio.Resultado;
import cemestre.orden.EstrategiaOrdenCombinacion;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Adapter entre el modelo de dominio ({@link Resultado}) y las clases de vista
 * de la interfaz ({@link CombinacionVista}, {@link OpcionOrden}).
 * La GUI no conoce el dominio, y el dominio no conoce la GUI.
 */
public final class AdaptadorVista {

    private AdaptadorVista() {
    }

    /** Convierte un resultado del dominio en una combinación lista para mostrar. */
    public static CombinacionVista aVista(Resultado resultado) {
        List<CursoVista> cursos = resultado.getGrupos().stream()
                .map(AdaptadorVista::aCursoVista)
                .toList();
        return new CombinacionVista(String.valueOf(resultado.getId()), cursos,
                resultado.cumple(), resultado.getRazon());
    }

    /**
     * Crea una opción del selector por cada estrategia de orden. La comparación se hace
     * con la estrategia del dominio, buscando cada combinación de la vista por su id.
     */
    public static List<OpcionOrden> opcionesDeOrden(List<EstrategiaOrdenCombinacion> estrategias,
                                                    List<Resultado> resultados) {
        Map<String, Resultado> porId = new HashMap<>();
        for (Resultado resultado : resultados) {
            porId.put(String.valueOf(resultado.getId()), resultado);
        }
        return estrategias.stream()
                .map(estrategia -> new OpcionOrden(estrategia.nombre(),
                        (a, b) -> estrategia.comparador().compare(
                                porId.get(a.id()), porId.get(b.id()))))
                .toList();
    }

    private static CursoVista aCursoVista(Grupo grupo) {
        List<BloqueVista> bloques = grupo.getHorarios().stream()
                .map(AdaptadorVista::aBloqueVista)
                .toList();
        return new CursoVista(grupo.getCodigo(), grupo.getCurso().getNombre(),
                grupo.getNumero(), grupo.getCurso().getCreditos(), bloques);
    }

    /** "MIE 07:30-09:20" -> BloqueVista("MIE", 730, 920). */
    private static BloqueVista aBloqueVista(Horario horario) {
        return new BloqueVista(horario.getDia(), aHhmm(horario.getInicio()), aHhmm(horario.getFin()));
    }

    /** "07:30" -> 730, el formato HHMM que usa la vista. */
    private static int aHhmm(String hora) {
        return Integer.parseInt(hora.replace(":", ""));
    }
}
