package ar.edu.utn.excepcion;

/**
 *
 * @author Maaj
 * 
 * error de regla de negocio del cine como butaca ocupada, datos invalidos, funcion superpuestas, etc.
 * 
 */
public class NegocioException extends Exception {
    
    /**
     * Crea el error con el texto que se le va a mostrar al usuario.
     */
    public NegocioException(String mensaje) {
        super(mensaje);
    }
}
