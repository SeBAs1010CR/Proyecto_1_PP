package cemestre.patrones; // Paquete destinado a patrones de diseño

import cemestre.dominio.ResultadoCombinacion; // Modelo de salida
import cemestre.orden.EstrategiaOrdenCombinacion; // Estrategia de ordenamiento intercambiable
import cemestre.orden.OrdenPorVeredicto; // Estrategia por defecto
import java.io.IOException; // Excepción ante fallos de lectura de archivo
import java.nio.charset.StandardCharsets; // Codificación UTF-8 explícita y multiplataforma
import java.nio.file.Files; // Operaciones modernas y seguras con archivos
import java.nio.file.Path; // Representación multiplataforma de rutas (Windows/macOS/Linux)
import java.util.ArrayList; // Lista mutable para acumular filas válidas
import java.util.List; // Tipo de retorno de la consulta
import java.util.Locale; // Normalización segura de texto para búsquedas
import java.util.Objects; // Validación de referencias no nulas

/**
 * Builder fluido para configurar y ejecutar una consulta sobre los resultados
 * exportados por la Etapa 3 (Prolog).
 */
public final class ConsultaResultadosBuilder {

    // Ruta por defecto relativa a Etapa4/ hacia la salida generada por Etapa3/
    private Path rutaResultados = Path.of("..", "Etapa3", "output", "resultados_etapa3.csv");
    // Separador de columnas estándar del CSV generado en Etapa 3
    private String separador = ";";
    // Si es true, filtra únicamente combinaciones cuyo veredicto sea "cumple"
    private boolean soloCumplen = false;
    // Filtro opcional por código o texto de curso (vacío = sin filtro por curso)
    private String filtroCurso = "";
    // Estrategia inicial por defecto; puede reemplazarse con cualquier EstrategiaOrdenCombinacion
    private EstrategiaOrdenCombinacion estrategia = new OrdenPorVeredicto();

    /**
     * Configura la ruta del archivo CSV de resultados a leer.
     *
     * @param ruta ruta válida del archivo (no nula).
     * @return la misma instancia del builder para encadenar llamadas.
     */
    public ConsultaResultadosBuilder conRutaResultados(Path ruta) {
        // Valida que la ruta no sea nula para evitar fallos tardíos
        this.rutaResultados = Objects.requireNonNull(ruta, "La ruta de resultados no puede ser nula");
        return this;
    }

    /**
     * Configura el carácter o cadena separadora de columnas del CSV.
     *
     * @param separador delimitador no nulo ni en blanco (ej. ";").
     * @return la misma instancia del builder.
     */
    public ConsultaResultadosBuilder conSeparador(String separador) {
        Objects.requireNonNull(separador, "El separador no puede ser nulo");
        if (separador.isBlank()) {
            throw new IllegalArgumentException("El separador no puede estar vacío o en blanco");
        }
        this.separador = separador;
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
     * Filtra combinaciones cuya cadena de cursos contenga el texto indicado
     * (por ejemplo un código de curso como "CE1101" o "MA1403").
     *
     * @param curso código o fragmento a buscar; si es nulo o vacío, no aplica filtro de curso.
     * @return la misma instancia del builder.
     */
    public ConsultaResultadosBuilder filtrarPorCurso(String curso) {
        // Normaliza a cadena vacía si viene nulo para facilitar la comparación posterior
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
     * Lee el archivo CSV configurado, aplica los filtros activos y ordena con la estrategia elegida.
     *
     * @return lista ordenada de {@link ResultadoCombinacion}.
     * @throws IOException si el archivo no existe o no puede leerse.
     */
    public List<ResultadoCombinacion> consultar() throws IOException {
        // Verifica existencia antes de leer para lanzar un mensaje claro con la ruta absoluta
        if (!Files.exists(rutaResultados)) {
            throw new IOException("No se encontró el archivo de resultados en: " + rutaResultados.toAbsolutePath());
        }

        // Lee todas las líneas usando UTF-8 para preservar tildes o caracteres especiales
        List<String> lineas = Files.readAllLines(rutaResultados, StandardCharsets.UTF_8);
        List<ResultadoCombinacion> resultados = new ArrayList<>();
        String filtroNormalizado = filtroCurso.toLowerCase(Locale.ROOT);

        for (int i = 0; i < lineas.size(); i++) {
            String linea = lineas.get(i).trim();

            // Ignora líneas vacías
            if (linea.isEmpty()) {
                continue;
            }

            // Omite la primera línea si corresponde al encabezado estándar del CSV
            if (i == 0 && esEncabezado(linea)) {
                continue;
            }

            // Limita a 4 columnas para que si 'razon' incluye el separador no se divida de más
            String[] columnas = linea.split(separador, 4);
            if (columnas.length < 4) {
                continue;
            }

            int id = parsearEnteroSeguro(columnas[0].trim(), i + 1);
            String cursos = columnas[1].trim();
            String veredicto = columnas[2].trim();
            String razon = columnas[3].trim();

            ResultadoCombinacion registro = new ResultadoCombinacion(id, cursos, veredicto, razon);

            // Aplica filtro de cumplimiento si está activo
            if (soloCumplen && !registro.cumple()) {
                continue;
            }

            // Aplica filtro por curso si se especificó un texto de búsqueda
            if (!filtroNormalizado.isEmpty()
                    && !registro.cursosRaw().toLowerCase(Locale.ROOT).contains(filtroNormalizado)) {
                continue;
            }

            resultados.add(registro);
        }

        // Delega el ordenamiento final a la estrategia configurada (patrón Strategy)
        return estrategia.ordenar(resultados);
    }

    /**
     * Cuenta cuántas combinaciones dentro de una lista cumplen las restricciones.
     *
     * @param resultados lista evaluada (no nula).
     * @return cantidad de elementos con {@code cumple() == true}.
     */
    public int contarCumplen(List<ResultadoCombinacion> resultados) {
        Objects.requireNonNull(resultados, "La lista de resultados no puede ser nula");
        return (int) resultados.stream()
                .filter(ResultadoCombinacion::cumple)
                .count();
    }

    /**
     * Detecta si la primera línea corresponde al encabezado estándar del CSV.
     */
    private boolean esEncabezado(String linea) {
        return linea.toLowerCase(Locale.ROOT).startsWith("combinacion" + separador.toLowerCase(Locale.ROOT));
    }

    /**
     * Convierte un texto a {@code int} sin lanzar excepción si el formato es inválido.
     */
    private int parsearEnteroSeguro(String texto, int valorRespaldo) {
        try {
            return Integer.parseInt(texto);
        } catch (NumberFormatException ex) {
            // Usa el número de fila como respaldo si el ID no es numérico
            return valorRespaldo;
        }
    }
}