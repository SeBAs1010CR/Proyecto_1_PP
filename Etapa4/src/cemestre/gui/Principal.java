package cemestre.gui;

import javax.swing.SwingUtilities;

/**
 * Punto de entrada de la etapa 4. Por ahora carga las combinaciones de
 * prueba; la integración con la salida real de Prolog llega por el
 * paquete de datos.
 */
public final class Principal {

    private Principal() { }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.mostrar(DatosDePrueba.combinaciones(),
                            DatosDePrueba.ordenes());
            ventana.setVisible(true);
        });
    }
}
