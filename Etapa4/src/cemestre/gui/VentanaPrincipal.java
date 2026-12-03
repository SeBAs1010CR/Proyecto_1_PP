package cemestre.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSplitPane;

/**
 * Ventana principal: a la izquierda la lista de combinaciones con su
 * selector de orden, a la derecha el horario semanal de la seleccionada.
 */
public class VentanaPrincipal extends JFrame {

    private final PanelCombinaciones panelCombinaciones = new PanelCombinaciones();
    private final PanelHorario panelHorario = new PanelHorario();

    public VentanaPrincipal() {
        super("CEmestre - Combinaciones de horario");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        panelCombinaciones.setAlSeleccionar(panelHorario::setCombinacion);

        JPanel izquierda = conMargen(panelCombinaciones);
        JPanel derecha = conMargen(panelHorario);
        JSplitPane division = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT,
                                             izquierda, derecha);
        division.setDividerLocation(540);
        add(division, BorderLayout.CENTER);

        setSize(new Dimension(1100, 650));
        setLocationRelativeTo(null);
    }

    public void mostrar(List<CombinacionVista> combinaciones,
                        List<OpcionOrden> ordenes) {
        panelCombinaciones.setOpcionesOrden(ordenes);
        panelCombinaciones.setCombinaciones(combinaciones);
    }

    private static JPanel conMargen(JPanel contenido) {
        JPanel envoltorio = new JPanel(new BorderLayout());
        envoltorio.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
        envoltorio.add(contenido, BorderLayout.CENTER);
        return envoltorio;
    }
}
