package cemestre.dominio;

import java.util.List;

/** Combinación rechazada por una política académica, con la razón que devolvió Prolog. */
public final class CombinacionRechazada extends Resultado {

    private final String razon;

    public CombinacionRechazada(int id, List<Grupo> grupos, String razon) {
        super(id, grupos);
        this.razon = razon;
    }

    @Override
    public String getVeredicto() {
        return "no_cumple";
    }

    @Override
    public String getRazon() {
        return razon;
    }
}
