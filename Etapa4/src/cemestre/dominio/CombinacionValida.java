package cemestre.dominio;

import java.util.List;

/** Combinación que cumple todas las políticas académicas. */
public final class CombinacionValida extends Resultado {

    public CombinacionValida(int id, List<Grupo> grupos) {
        super(id, grupos);
    }

    @Override
    public String getVeredicto() {
        return "cumple";
    }

    @Override
    public String getRazon() {
        return "Ninguna";
    }
}
