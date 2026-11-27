package ar.edu.utn.modelo;

/**
 *
 * @author Maaj
 */
/*
 enum de los tipos de entradas para facilitar su manejo
*/
public enum TipoEntrada {
    GENERAL,
    ESTUDIANTE;
    
    
    
    public Entrada crear(Butaca butaca) {
        switch (this) {
            case ESTUDIANTE:
                return new EntradaEstudiante(butaca);
            default:
                return new EntradaGeneral(butaca);
        }
    }


}
