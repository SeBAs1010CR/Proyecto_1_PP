package cemestre.gui;

/**
 * Bloque de horario de un grupo, con las horas en formato HHMM
 * (las 7:30 se representan como 730), igual que en las etapas anteriores.
 */
public record BloqueVista(String dia, int horaInicio, int horaFin) {

    /** Minutos desde medianoche, para ubicar el bloque en el horario. */
    public int inicioEnMinutos() {
        return (horaInicio / 100) * 60 + (horaInicio % 100);
    }

    public int finEnMinutos() {
        return (horaFin / 100) * 60 + (horaFin % 100);
    }

    public static String formatoHora(int hhmm) {
        return String.format("%02d:%02d", hhmm / 100, hhmm % 100);
    }
}
