package cemestre.patrones; // Paquete destinado a patrones de diseño

import cemestre.dominio.Grupo;
import cemestre.dominio.Resultado;
import cemestre.orden.EstrategiaOrdenCombinacion; // Estrategia de ordenamiento intercambiable
import cemestre.orden.OrdenPorVeredicto; // Estrategia por defecto
import java.io.IOException; // Excepción ante fallos de lectura de archivo
import java.nio.charset.StandardCharsets; // Codificación UTF-8 explícita y multiplataforma
import java.nio.file.Files; // Operaciones modernas y seguras con archivos
import java.nio.file.Path; // Representación multiplataforma de rutas (Windows/macOS/Linux)
import java.util.ArrayList; // Lista mutable para acumular filas válidas
import java.util.List; // Tipo de retorno de la consulta
import java.util.Locale; // Normalización segura de texto para búsquedas
import java.util.Map; // Catálogo de grupos indexado por clave "CODIGO-Gn"
import java.util.Objects; // Validación de referencias no nulas

/**
 * Builder fluido para configurar y ejecutar una consulta sobre los resultados
 * exportados por la Etapa 3 (Prolog). Usa el modelo {@link Resultado} y el
 * adaptador de la salida de Prolog, así que no hay un segundo modelo de datos.
 */
public final class ConsultaResultadosBuilder {

    // Ruta por defecto relativa a Etapa4/ hacia la salida de Prolog en la raíz del repositorio
    private Path rutaResultados = Path.of("..", "output", "resultados_etapa3.csv");
    // Si es true, filtra únicamente combinaciones que cumplen
    private boolean soloCumplen = false;
    // Filtro opcional por código de curso (vacío = sin filtro)
    private String filtroCurso = "";
    // Estrategia inicial por defecto; puede reemplazarse con cualquier EstrategiaOrdenCombinacion
    private EstrategiaOrdenCombinacion estrategia = new OrdenPorVeredicto();
    // Catálogo de grupos ("CODIGO-Gn" -> Grupo); se necesita para resolver cada combinación
    private Map<String, Grupo> grupos = null;
    // Adaptador de la línea de Prolog a Resultado
    private final AdaptadorResultadoPrologCsv adaptador = new AdaptadorResultadoPrologCsv();

    /**
     * Configura la ruta del archivo CSV de resultados a leer.
     *
     * @param ruta ruta válida del archivo (no nula).
     * @return la misma instancia del builder para encadenar llamadas.
     */
    public ConsultaResultadosBuilder conRutaResultados(Path ruta) {
        this.rutaResultados = Objects.requireNonNull(ruta, "La ruta de resultados no puede ser nula");
        return this;
    }

    /**
     * Configura el catálogo de grupos con el que se resuelven los cursos de cada combinación.
     *
     * @param grupos mapa "CODIGO-Gn" -> Grupo, cargado con {@code CargadorDatos} (no nulo).
     * @return la misma instancia del builder.
     */
    public ConsultaResultadosBuilder conGrupos(Map<String, Grupo> grupos) {
        this.grupos = Objects.requireNonNull(grupos, "El catálogo de grupos no puede ser nulo");
        return this;
    }

    /**
     * Indica si se deben conservar solo las combinaciones válidas ("cumple").
     *
     * @param soloCumplen {@code true} para filtrar solo válidas; {@code false} para incluir todas.
     * @return la misma instancia del builder.
     */
    public ConsultaResultadosBuilder filtrarSoloCumplen(boolean soloCumplen) {
        this.soloCumplen = soloCumplen;
        return this;
    }

    /**
     * Conserva solo las combinaciones que contienen un curso cuyo código contenga el texto indicado
     * (por ejemplo "CE1101" o "MA1403").
     *
     * @param curso código o fragmento a buscar; si es nulo o vacío, no aplica filtro.
     * @return la misma instancia del builder.
     */
    public ConsultaResultadosBuilder filtrarPorCurso(String curso) {
        this.filtroCurso = (curso == null) ? "" : curso.trim();
        return this;
    }

    /**
     * Asigna la estrategia del patrón Strategy que definirá el orden final.
     *
     * @param estrategia implementación no nula de {@link EstrategiaOrdenCombinacion}.
     * @return la misma instancia del builder.
     */
    public ConsultaResultadosBuilder conEstrategia(EstrategiaOrdenCombinacion estrategia) {
        this.estrategia = Objects.requireNonNull(estrategia, "La estrategia de ordenamiento no puede ser nula");
        return this;
    }

    /**
     * Lee el archivo configurado, aplica los filtros activos y ordena con la estrategia elegida.
     *
     * @return lista ordenada de {@link Resultado}.
     * @throws IOException si el archivo no existe o no puede leerse.
     * @throws IllegalStateException si no se configuró el catálogo con {@link #conGrupos(Map)}.
     */
    public List<Resultado> consultar() throws IOException {
        if (grupos == null) {
            throw new IllegalStateException("Falta el catálogo: llama a conGrupos(...) antes de consultar()");
        }
        if (!Files.exists(rutaResultados)) {
            throw new IOException("No se encontró el archivo de resultados en: " + rutaResultados.toAbsolutePath());
        }

        List<String> lineas = Files.readAllLines(rutaResultados, StandardCharsets.UTF_8);
        List<Resultado> resultados = new ArrayList<>();
        String filtroNormalizado = filtroCurso.toLowerCase(Locale.ROOT);

        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();
            // Ignora líneas vacías y el encabezado "combinacion;cursos;veredicto;razon"
            if (linea.isEmpty() || (i == 0 && linea.toLowerCase(Locale.ROOT).startsWith("combinacion;"))) {
                continue;
            }

            Resultado registro = adaptador.adaptar(linea, grupos);

            if (soloCumplen && !registro.cumple()) {
                continue;
            }
            if (!filtroNormalizado.isEmpty() && noContieneCurso(registro, filtroNormalizado)) {
                continue;
            }
            resultados.add(registro);
        }

        // Delega el ordenamiento final a la estrategia configurada (patrón Strategy)
        return estrategia.ordenar(resultados);
    }

    /**
     * Cuenta cuántas combinaciones de la lista cumplen las restricciones.
     *
     * @param resultados lista evaluada (no nula).
     * @return cantidad de elementos con {@code cumple() == true}.
     */
    public int contarCumplen(List<Resultado> resultados) {
        Objects.requireNonNull(resultados, "La lista de resultados no puede ser nula");
        return (int) resultados.stream().filter(Resultado::cumple).count();
    }

    private static boolean noContieneCurso(Resultado resultado, String filtroMinusculas) {
        return resultado.getGrupos().stream()
                .noneMatch(g -> g.getClave().toLowerCase(Locale.ROOT).contains(filtroMinusculas));
    }
}
