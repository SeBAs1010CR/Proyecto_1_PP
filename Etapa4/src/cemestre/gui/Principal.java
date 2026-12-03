package cemestre.gui;

import cemestre.datos.CargadorDatos;
import cemestre.dominio.Grupo;
import cemestre.dominio.Horario;
import cemestre.dominio.Resultado;

import javax.swing.DefaultListModel;
import javax.swing.JFrame;
import javax.swing.JList;
import javax.swing.JScrollPane; 
import javax.swing.JSplitPane;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.WindowConstants;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

/**
 * Ventana principal: lista las combinaciones (válidas y rechazadas con su razón)
 * y muestra el detalle de la combinación seleccionada.
 *
 * Uso desde Etapa4/:
 *   java -cp out cemestre.gui.Principal [catalogo.csv] [resultados.csv]
 */
public final class Principal {

    private static final String CATALOGO_POR_DEFECTO = "../output/catalogo_salida.csv";
    private static final String RESULTADOS_POR_DEFECTO = "../output/resultados_etapa3.csv";

    private final DefaultListModel<Resultado> modelo = new DefaultListModel<>();
    private final JTextArea detalle = new JTextArea();

    public static void main(String[] args) throws Exception {
        Path catalogo = Path.of(args.length > 0 ? args[0] : CATALOGO_POR_DEFECTO);
        Path resultados = Path.of(args.length > 1 ? args[1] : RESULTADOS_POR_DEFECTO);

        CargadorDatos cargador = new CargadorDatos();
        Map<String, Grupo> grupos = cargador.cargarCatalogo(catalogo);
        List<Resultado> lista = cargador.cargarResultados(resultados, grupos);

        SwingUtilities.invokeLater(() -> new Principal().mostrar(lista));
    }

    private void mostrar(List<Resultado> resultados) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignorado) {
            // Si no se puede cambiar el aspecto, se usa el predeterminado.
        }

        resultados.forEach(modelo::addElement);

        JList<Resultado> lista = new JList<>(modelo);
        lista.addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                mostrarDetalle(lista.getSelectedValue());
            }
        });

        detalle.setEditable(false);
        detalle.setMargin(new java.awt.Insets(10, 10, 10, 10));

        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                new JScrollPane(lista), new JScrollPane(detalle));
        division.setDividerLocation(420);

        JFrame ventana = new JFrame("CEmestre - Etapa 4");
        ventana.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        ventana.add(division);
        ventana.setSize(900, 500);
        ventana.setLocationRelativeTo(null);
        ventana.setVisible(true);

        if (!resultados.isEmpty()) {
            lista.setSelectedIndex(0);
        }
    }

    private void mostrarDetalle(Resultado resultado) {
        if (resultado == null) {
            detalle.setText("");
            return;
        }
        StringBuilder texto = new StringBuilder();
        texto.append(resultado.describir()).append("\n");
        texto.append("Créditos totales: ").append(resultado.getCreditos()).append("\n\n");
        for (Grupo grupo : resultado.getGrupos()) {
            texto.append(grupo.getCodigo()).append("  ")
                    .append(grupo.getCurso().getNombre())
                    .append("  (grupo ").append(grupo.getNumero()).append(")\n");
            for (Horario horario : grupo.getHorarios()) {
                texto.append("      ").append(horario).append("\n");
            }
        }
        detalle.setText(texto.toString());
        detalle.setCaretPosition(0);
    }
}
