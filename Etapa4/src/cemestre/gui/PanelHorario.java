package cemestre.gui;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.util.List;
import javax.swing.JPanel;

/**
 * Horario semanal (tipo TEC-Digital) de la combinación seleccionada.
 * Cada bloque muestra el código del curso, el nombre y el número de grupo.
 */
public class PanelHorario extends JPanel {

    private static final String[] DIAS = {"LUN", "MAR", "MIE", "JUE", "VIE", "SAB"};
    private static final int HORA_PRIMERA = 7;   // 07:00
    private static final int HORA_ULTIMA = 22;   // 22:00
    private static final int MARGEN_IZQ = 48;
    private static final int MARGEN_SUP = 28;

    private static final Color[] COLORES_CURSO = {
        new Color(174, 214, 241), new Color(171, 235, 198),
        new Color(250, 215, 160), new Color(215, 189, 226),
        new Color(245, 183, 177), new Color(163, 228, 215),
        new Color(249, 231, 159)
    };

    private CombinacionVista combinacion;

    public void setCombinacion(CombinacionVista nueva) {
        this.combinacion = nueva;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                            RenderingHints.VALUE_ANTIALIAS_ON);

        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, getWidth(), getHeight());

        dibujarCuadricula(g2);
        if (combinacion != null) {
            dibujarBloques(g2);
        }
    }

    private int anchoDia() {
        return (getWidth() - MARGEN_IZQ) / DIAS.length;
    }

    private double altoPorMinuto() {
        int minutosVisibles = (HORA_ULTIMA - HORA_PRIMERA) * 60;
        return (getHeight() - MARGEN_SUP) / (double) minutosVisibles;
    }

    /** Convierte minutos desde medianoche a coordenada vertical del panel. */
    private int aY(int minutos) {
        int desdeInicio = minutos - HORA_PRIMERA * 60;
        return MARGEN_SUP + (int) Math.round(desdeInicio * altoPorMinuto());
    }

    private void dibujarCuadricula(Graphics2D g2) {
        g2.setFont(getFont().deriveFont(Font.PLAIN, 11f));

        for (int d = 0; d < DIAS.length; d++) {
            int x = MARGEN_IZQ + d * anchoDia();
            g2.setColor(new Color(235, 235, 235));
            g2.drawLine(x, MARGEN_SUP, x, getHeight());
            g2.setColor(Color.DARK_GRAY);
            g2.drawString(DIAS[d], x + anchoDia() / 2 - 12, 18);
        }

        for (int hora = HORA_PRIMERA; hora <= HORA_ULTIMA; hora++) {
            int y = aY(hora * 60);
            g2.setColor(new Color(235, 235, 235));
            g2.drawLine(MARGEN_IZQ, y, getWidth(), y);
            g2.setColor(Color.GRAY);
            g2.drawString(String.format("%02d:00", hora), 6, y + 4);
        }
    }

    private void dibujarBloques(Graphics2D g2) {
        List<CursoVista> cursos = combinacion.cursos();
        for (int i = 0; i < cursos.size(); i++) {
            CursoVista curso = cursos.get(i);
            Color color = COLORES_CURSO[i % COLORES_CURSO.length];
            for (BloqueVista bloque : curso.bloques()) {
                dibujarBloque(g2, curso, bloque, color);
            }
        }
    }

    private void dibujarBloque(Graphics2D g2, CursoVista curso,
                               BloqueVista bloque, Color color) {
        int dia = indiceDia(bloque.dia());
        if (dia < 0) return;

        int x = MARGEN_IZQ + dia * anchoDia() + 2;
        int y = aY(bloque.inicioEnMinutos());
        int alto = aY(bloque.finEnMinutos()) - y;
        int ancho = anchoDia() - 4;

        g2.setColor(color);
        g2.fillRoundRect(x, y, ancho, alto, 8, 8);
        g2.setColor(color.darker());
        g2.setStroke(new BasicStroke(1.2f));
        g2.drawRoundRect(x, y, ancho, alto, 8, 8);

        g2.setColor(Color.BLACK);
        g2.setFont(getFont().deriveFont(Font.BOLD, 11f));
        g2.drawString(curso.codigo() + " G" + curso.grupo(), x + 6, y + 14);

        g2.setFont(getFont().deriveFont(Font.PLAIN, 10f));
        g2.drawString(recortar(g2, curso.nombre(), ancho - 12), x + 6, y + 27);
        g2.drawString(BloqueVista.formatoHora(bloque.horaInicio()) + "-"
                      + BloqueVista.formatoHora(bloque.horaFin()), x + 6, y + 40);
    }

    private int indiceDia(String dia) {
        for (int i = 0; i < DIAS.length; i++) {
            if (DIAS[i].equalsIgnoreCase(dia)) return i;
        }
        return -1;
    }

    /** Acorta el texto con puntos suspensivos si no cabe en el bloque. */
    private String recortar(Graphics2D g2, String texto, int anchoMaximo) {
        FontMetrics medidas = g2.getFontMetrics();
        if (medidas.stringWidth(texto) <= anchoMaximo) return texto;
        String recortado = texto;
        while (recortado.length() > 3
               && medidas.stringWidth(recortado + "...") > anchoMaximo) {
            recortado = recortado.substring(0, recortado.length() - 1);
        }
        return recortado + "...";
    }
}
