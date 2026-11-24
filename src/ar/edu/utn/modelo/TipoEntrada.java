package ar.edu.utn.modelo;

/**
 *
 * @author Maaj
 */
public enum TipoEntrada {
    GENERAL("General"),
    ESTUDIANTE("Estudiante");

    private final String etiqueta;

    TipoEntrada(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public Entrada crear(Butaca butaca, double precioBase) {
        switch (this) {
            case ESTUDIANTE:
                return new EntradaEstudiante(butaca, precioBase);
            default:
                return new EntradaGeneral(butaca, precioBase);
        }
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
