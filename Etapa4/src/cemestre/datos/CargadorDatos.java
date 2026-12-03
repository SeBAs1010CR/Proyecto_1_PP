package cemestre.datos;

import cemestre.dominio.Curso;
import cemestre.dominio.Grupo;
import cemestre.dominio.Resultado;
import cemestre.patrones.AdaptadorCatalogoCsv;
import cemestre.patrones.AdaptadorResultadoPrologCsv;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Carga la salida de C (catálogo) y la de Prolog (resultados) en el modelo de objetos.
 * No genera combinaciones, no valida reglas y no recalcula choques.
 */
public final class CargadorDatos {

    private final AdaptadorCatalogoCsv adaptadorCatalogo = new AdaptadorCatalogoCsv();
    private final AdaptadorResultadoPrologCsv adaptadorResultado = new AdaptadorResultadoPrologCsv();

    /**
     * Lee output/catalogo_salida.csv.
     * Devuelve los grupos indexados por clave "CODIGO-Gn".
     * Si un grupo aparece dos veces, se conserva el primero.
     */
    public Map<String, Grupo> cargarCatalogo(Path ruta) throws IOException {
        Map<String, Curso> cursos = new HashMap<>();
        Map<String, Grupo> grupos = new HashMap<>();
        for (String linea : lineasSinEncabezado(ruta)) {
            Grupo grupo = adaptadorCatalogo.adaptar(linea, cursos);
            grupos.putIfAbsent(grupo.getClave(), grupo);
        }
        return grupos;
    }

    /**
     * Lee output/resultados_etapa3.csv y devuelve un Resultado por línea.
     * Necesita el catálogo ya cargado para resolver cada grupo.
     */
    public List<Resultado> cargarResultados(Path ruta, Map<String, Grupo> grupos) throws IOException {
        List<Resultado> resultados = new ArrayList<>();
        for (String linea : lineasSinEncabezado(ruta)) {
            resultados.add(adaptadorResultado.adaptar(linea, grupos));
        }
        return resultados;
    }

    /** Lee todas las líneas no vacías, sin la primera (encabezado). */
    private List<String> lineasSinEncabezado(Path ruta) throws IOException {
        List<String> lineas = new ArrayList<>();
        List<String> todas = Files.readAllLines(ruta, StandardCharsets.UTF_8);
        for (int i = 1; i < todas.size(); i++) {
            if (!todas.get(i).isBlank()) {
                lineas.add(todas.get(i));
            }
        }
        return lineas;
    }
}
