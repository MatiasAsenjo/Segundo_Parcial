package ar.edu.utn.servicio;

import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.Cine;
import ar.edu.utn.modelo.Repositorio;
import java.util.List;
/**
 *
 * @author Maaj
 */
public abstract class Servicio<T> {
    
    protected final Cine cine;

    public Servicio(Cine cine) {
        this.cine = cine;
    }
    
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
