package cemestre.dominio;

import java.util.List;

/**
 * Un grupo de un curso con sus bloques horarios.
 * La lista de horarios se copia al construir y no se puede modificar desde afuera.
 */
public final class Grupo {

    private final Curso curso;
    private final int numero;
    private final String tipo;
    private final String profesor;
    private final List<Horario> horarios;

    public Grupo(Curso curso, int numero, String tipo, String profesor, List<Horario> horarios) {
        if (curso == null) {
            throw new IllegalArgumentException("El grupo necesita un curso");
        }
        this.curso = curso;
        this.numero = numero;
        this.tipo = tipo;
        this.profesor = profesor;
        this.horarios = List.copyOf(horarios);
    }

    public Curso getCurso() {
        return curso;
    }

    public String getCodigo() {
        return curso.getCodigo();
    }

    public int getNumero() {
        return numero;
    }

    public String getTipo() {
        return tipo;
    }

    public String getProfesor() {
        return profesor;
    }

    public List<Horario> getHorarios() {
        return horarios;
    }

    /** Clave única del grupo, con el mismo formato de la salida de Prolog: "CE1101-G3". */
    public String getClave() {
        return curso.getCodigo() + "-G" + numero;
    }

    @Override
    public String toString() {
        return getClave();
    }
}
