package cemestre.dominio;

/**
 * Curso del catálogo. Un mismo curso puede tener varios grupos.
 */
public final class Curso {

    private final String codigo;
    private final String nombre;
    private final int creditos;
    private final String area;
    private final String carrera;

    public Curso(String codigo, String nombre, int creditos, String area, String carrera) {
        if (codigo == null || codigo.isBlank()) {
            throw new IllegalArgumentException("El curso necesita código");
        }
        if (creditos < 0) {
            throw new IllegalArgumentException("Créditos negativos en " + codigo);
        }
        this.codigo = codigo;
        this.nombre = nombre;
        this.creditos = creditos;
        this.area = area;
        this.carrera = carrera;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCreditos() {
        return creditos;
    }

    public String getArea() {
        return area;
    }

    public String getCarrera() {
        return carrera;
    }

    @Override
    public String toString() {
        return codigo + " " + nombre;
    }
}
