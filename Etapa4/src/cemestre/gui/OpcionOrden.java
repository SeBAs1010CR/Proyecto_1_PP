package cemestre.gui;

import java.util.Comparator;

/**
 * Opción del selector de orden: un nombre visible y el comparador que
 * aplica. Los criterios reales (Strategy) se registran envolviéndolos
 * en una de estas opciones, así la interfaz no conoce sus clases.
 */
public record OpcionOrden(String nombre,
                          Comparator<CombinacionVista> comparador) {

    @Override
    public String toString() {
        return nombre;
    }
}
