package cemestre.dominio;

/**
 * Bloque horario de un grupo, por ejemplo "MIE 07:30-09:20".
 * Es inmutable: todos sus campos son privados y final.
 */
public final class Horario {

    private final String dia;
    private final String inicio;
    private final String fin;

    public Horario(String dia, String inicio, String fin) {
        if (blanco(dia) || blanco(inicio) || blanco(fin)) {
            throw new IllegalArgumentException(
                    "Horario incompleto: " + dia + " " + inicio + "-" + fin);
        }
        this.dia = dia;
        this.inicio = inicio;
        this.fin = fin;
    }

    public String getDia() {
        return dia;
    }

    public String getInicio() {
        return inicio;
    }

    public String getFin() {
        return fin;
    }

    private static boolean blanco(String texto) {
        return texto == null || texto.isBlank();
    }

    @Override
    public String toString() {
        return dia + " " + inicio + "-" + fin;
    }
}
