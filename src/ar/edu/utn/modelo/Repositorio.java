package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Maaj
 */
public class Repositorio<T> implements Serializable {

    private final List<T> elementos = new ArrayList<>();

    public void agregar(T elemento) {
        if (elemento == null) {
            throw new IllegalArgumentException("No se puede agregar un elemento nulo");
        }
        elementos.add(elemento);
    }

    public boolean eliminar(T elemento) {
        return elementos.remove(elemento);
    }

    public boolean contiene(T elemento) {
        return elementos.contains(elemento);
    }

    public List<T> listar() {
        return new ArrayList<>(elementos);
    }

    public int cantidad() {
        return elementos.size();
    }
}
