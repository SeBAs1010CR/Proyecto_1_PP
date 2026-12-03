package cemestre.dominio;

import java.util.List;

/**
 * Resultado de evaluar una combinación de horario (salida de Prolog).
 * Clase abstracta con dos subclases: CombinacionValida y CombinacionRechazada.
 * Cada subclase define su veredicto y su razón (polimorfismo).
 */
public abstract class Resultado {

    private final int id;
    private final List<Grupo> grupos;

    protected Resultado(int id, List<Grupo> grupos) {
        this.id = id;
        this.grupos = List.copyOf(grupos);
    }

    public int getId() {
        return id;
    }

    public List<Grupo> getGrupos() {
        return grupos;
    }

    /** Suma de créditos de los cursos de la combinación. */
    public int getCreditos() {
        return grupos.stream().mapToInt(g -> g.getCurso().getCreditos()).sum();
    }

    /** Cantidad de cursos (grupos) de la combinación. */
    public int cantidadCursos() {
        return grupos.size();
    }

    /** {@code true} si la combinación cumple todas las políticas. */
    public boolean cumple() {
        return "cumple".equals(getVeredicto());
    }

    public abstract String getVeredicto();

    public abstract String getRazon();

    public String describir() {
        return "Combinación " + id + ": " + getVeredicto() + " (" + getRazon() + ")";
    }

    @Override
    public String toString() {
        return describir();
    }
}
