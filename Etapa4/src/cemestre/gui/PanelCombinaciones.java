package cemestre.gui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;

/**
 * Panel con la lista de combinaciones (válidas y rechazadas con su razón)
 * y el selector de criterio de orden.
 */
public class PanelCombinaciones extends JPanel {

    private static final String[] COLUMNAS =
        {"Combinación", "Cursos", "Créditos", "Veredicto", "Razón"};

    private final List<CombinacionVista> combinaciones = new ArrayList<>();
    private final ModeloTabla modelo = new ModeloTabla();
    private final JTable tabla = new JTable(modelo);
    private final JComboBox<OpcionOrden> selectorOrden = new JComboBox<>();
    private Consumer<CombinacionVista> alSeleccionar = combinacion -> { };

    public PanelCombinaciones() {
        super(new BorderLayout(8, 8));

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.LEFT));
        barra.add(new JLabel("Ordenar por:"));
        barra.add(selectorOrden);
        add(barra, BorderLayout.NORTH);

        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabla.setDefaultRenderer(Object.class, new RendedorVeredicto());
        tabla.getColumnModel().getColumn(0).setPreferredWidth(90);
        tabla.getColumnModel().getColumn(1).setPreferredWidth(240);
        tabla.getColumnModel().getColumn(4).setPreferredWidth(260);
        add(new JScrollPane(tabla), BorderLayout.CENTER);

        tabla.getSelectionModel().addListSelectionListener(evento -> {
            if (evento.getValueIsAdjusting()) return;
            int fila = tabla.getSelectedRow();
            if (fila >= 0 && fila < combinaciones.size()) {
                alSeleccionar.accept(combinaciones.get(fila));
            }
        });

        selectorOrden.addActionListener(evento -> ordenar());
    }

    public void setCombinaciones(List<CombinacionVista> nuevas) {
        combinaciones.clear();
        combinaciones.addAll(nuevas);
        ordenar();
    }

    public void setOpcionesOrden(List<OpcionOrden> opciones) {
        selectorOrden.removeAllItems();
        for (OpcionOrden opcion : opciones) {
            selectorOrden.addItem(opcion);
        }
    }

    public void setAlSeleccionar(Consumer<CombinacionVista> accion) {
        this.alSeleccionar = accion;
    }

    private void ordenar() {
        OpcionOrden opcion = (OpcionOrden) selectorOrden.getSelectedItem();
        if (opcion != null) {
            combinaciones.sort(opcion.comparador());
        }
        modelo.fireTableDataChanged();
        if (!combinaciones.isEmpty()) {
            tabla.setRowSelectionInterval(0, 0);
        }
    }

    /** Modelo de la tabla sobre la lista de combinaciones. */
    private class ModeloTabla extends AbstractTableModel {

        @Override
        public int getRowCount() {
            return combinaciones.size();
        }

        @Override
        public int getColumnCount() {
            return COLUMNAS.length;
        }

        @Override
        public String getColumnName(int columna) {
            return COLUMNAS[columna];
        }

        @Override
        public Object getValueAt(int fila, int columna) {
            CombinacionVista combinacion = combinaciones.get(fila);
            return switch (columna) {
                case 0 -> combinacion.id();
                case 1 -> combinacion.resumenCursos();
                case 2 -> combinacion.creditosTotales();
                case 3 -> combinacion.veredictoTexto();
                default -> combinacion.razon();
            };
        }
    }

    /** Pinta en verde las combinaciones que cumplen y en rojo las rechazadas. */
    private class RendedorVeredicto extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(JTable tabla, Object valor,
                boolean seleccionada, boolean conFoco, int fila, int columna) {
            Component celda = super.getTableCellRendererComponent(
                tabla, valor, seleccionada, conFoco, fila, columna);
            if (!seleccionada) {
                boolean cumple = combinaciones.get(fila).cumple();
                celda.setForeground(cumple ? new Color(0, 110, 0)
                                           : new Color(150, 20, 20));
            }
            return celda;
        }
    }
}
