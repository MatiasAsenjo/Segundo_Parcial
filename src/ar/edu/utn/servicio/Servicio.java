package ar.edu.utn.servicio;

import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.Cine;
import ar.edu.utn.modelo.Repositorio;
import java.util.List;
/**
 *
 * @author Maaj
 * 
 * es una clase abstracta y generica para que de esa forma se junte en un solo lugar las operaciones comunes de todos los servicios,
 * permita que el mismo molde sirva para distintos tipos, evite que alguien instancie Servicio por sí solo 
 *  y obligue a cada hijo a indicar de dónde saca sus datos mediante getRepositorio()
 */
public abstract class Servicio<T> {
    
    protected final Cine cine;

    public Servicio(Cine cine) {
        this.cine = cine;
    }
    
    /**
     * es un metodo abstracto el cual cada hijo devuelve el repositorio de su entidad. El padre lo usa sin saber cual es.
     */
    protected abstract Repositorio<T> getRepositorio();

    public List<T> listarTodos() {
        return getRepositorio().listar();
    }

    public int cantidad() {
        return getRepositorio().cantidad();
    }
    
    protected void exigirRegistrado(T elemento, String mensaje) throws NegocioException {
        if (elemento == null || !getRepositorio().contiene(elemento)) {
            throw new NegocioException(mensaje);
        }
    }
    
}
