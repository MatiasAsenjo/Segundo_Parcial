package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;


/**
 *
 * @author Maaj
 */

/** Esta clase sirve para guardar y administrar listas de objetos de cualquier tipo en una sola
 * clase, evitando repetir codigo para cada entidad del cine y asegurando que
 * cada repositorio solo acepte el tipo que le corresponde. 
 * Las busquedas especificas las hace cada servicio,
 * y es Serializable para guardarse junto con Cine.
 **/

public class Repositorio<T> implements Serializable {
    
    // Lista interna. Es privada para que solo se modifique con los metodos de esta clase.
    private final List<T> elementos = new ArrayList<>();
    
    //metodos para manejar las listas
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
