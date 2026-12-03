package cemestre.patrones;

import cemestre.dominio.Curso;
import cemestre.dominio.Grupo;
import cemestre.dominio.Horario;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Adapter: convierte una línea de output/catalogo_salida.csv (salida de C)
 * en un objeto Grupo. El resto del sistema no conoce el formato del CSV.
 *
 * Columnas (separadas por ';'):
 * 0 codigo, 1 nombre, 2 creditos, 3 grupo, 4 tipo, 5 profesor,
 * 6 horarios ("MIE 07:30-09:20|VIE 07:30-09:20"), ..., 11 carrera, 12 area.
 */
public final class AdaptadorCatalogoCsv {

    private static final int COLUMNAS = 13;

    /**
     * Adapta una línea del catálogo. Si el curso aún no está en el mapa, lo crea
     * y lo guarda para que los grupos del mismo curso compartan el mismo Curso.
     */
    public Grupo adaptar(String linea, Map<String, Curso> cursos) {
        String[] c = linea.split(";", -1);
        if (c.length != COLUMNAS) {
            throw new IllegalArgumentException(
                    "Se esperaban " + COLUMNAS + " columnas y llegaron " + c.length + ": " + linea);
        }
        String codigo = c[0].trim();
        Curso curso = cursos.computeIfAbsent(codigo, k -> new Curso(
                k,
                c[1].trim(),
                Integer.parseInt(c[2].trim()),
                c[12].trim(),
                c[11].trim()));
        return new Grupo(
                curso,
                Integer.parseInt(c[3].trim()),
                c[4].trim(),
                c[5].trim(),
                parsearHorarios(c[6].trim()));
    }

    /** "MIE 07:30-09:20|VIE 07:30-09:20" -> lista de Horario. */
    private List<Horario> parsearHorarios(String texto) {
        List<Horario> horarios = new ArrayList<>();
        if (texto.isEmpty()) {
            return horarios;
        }
        for (String bloque : texto.split("\\|")) {
            String[] diaYRango = bloque.trim().split(" ");
            String[] inicioYFin = diaYRango[1].split("-");
            horarios.add(new Horario(diaYRango[0], inicioYFin[0], inicioYFin[1]));
        }
        return horarios;
    }
}
