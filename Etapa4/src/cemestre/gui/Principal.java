package cemestre.gui;

import cemestre.datos.CargadorDatos;
import cemestre.dominio.Grupo;
import cemestre.dominio.Resultado;
import cemestre.orden.EstrategiaOrdenCombinacion;
import cemestre.orden.OrdenPorCantidadCursos;
import cemestre.orden.OrdenPorCantidadCursosAscendente;
import cemestre.orden.OrdenPorCreditos;
import cemestre.orden.OrdenPorDiasTEC;
import cemestre.orden.OrdenPorHoraPromedio;
import cemestre.orden.OrdenPorHuecos;
import cemestre.orden.OrdenPorId;
import cemestre.orden.OrdenPorVeredicto;
import cemestre.patrones.ConsultaResultadosBuilder;

import javax.swing.SwingUtilities;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Punto de entrada de la etapa 4. Carga el catálogo de C y los resultados de Prolog
 * (la consulta usa el Builder y la estrategia de orden por defecto) y muestra la ventana.
 *
 * Uso desde Etapa4/:
 *   java -cp out cemestre.gui.Principal [catalogo.csv] [resultados.csv]
 */
public final class Principal {

    private static final String CATALOGO_POR_DEFECTO = "../output/catalogo_salida.csv";
    private static final String RESULTADOS_POR_DEFECTO = "../output/resultados_etapa3.csv";

    private Principal() { }

    public static void main(String[] args) throws Exception {
        Path catalogo = Path.of(args.length > 0 ? args[0] : CATALOGO_POR_DEFECTO);
        Path resultados = Path.of(args.length > 1 ? args[1] : RESULTADOS_POR_DEFECTO);

        Map<String, Grupo> grupos = new CargadorDatos().cargarCatalogo(catalogo);
        List<Resultado> consulta = new ConsultaResultadosBuilder()
                .conRutaResultados(resultados)
                .conGrupos(grupos)
                .consultar();

        List<CombinacionVista> vistas = consulta.stream()
                .map(AdaptadorVista::aVista)
                .toList();
        List<OpcionOrden> ordenes = AdaptadorVista.opcionesDeOrden(
                List.<EstrategiaOrdenCombinacion>of(
                        new OrdenPorVeredicto(),
                        new OrdenPorId(),
                        new OrdenPorCantidadCursos(),
                        new OrdenPorCantidadCursosAscendente(),
                        new OrdenPorDiasTEC(),
                        new OrdenPorHuecos(),
                        new OrdenPorHoraPromedio(),
                        new OrdenPorCreditos()),
                consulta);

        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.mostrar(vistas, ordenes);
            ventana.setVisible(true);
        });
    }
}
