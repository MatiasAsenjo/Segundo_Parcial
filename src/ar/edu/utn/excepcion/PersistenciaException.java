package ar.edu.utn.excepcion;

/**
 *
 * @author Maaj
 * 
 * error de ACCESO A DATOS (no se pudo leer o escribir el archivo de datos o el CSV
 */
public class PersistenciaException extends Exception{
    
    
    // Error sin causa tecnica como por ejemplo: el archivo no contiene un Cine valido.
    
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
    
    
    
     //Error con la causa original encadenada, util para diagnosticar.
    
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}
