
package ar.edu.utn.modelo;

import java.io.Serializable;


/**
 *
 * @author Maaj
 */
public class Cine implements Serializable {
    
    /*le paso en repositorio generico a cada entidad, de esa forma me permite manejar clases de distintos tipos sin retetir codigo */
    private final Repositorio<Pelicula> peliculas = new Repositorio<>();
    private final Repositorio<Sala> salas = new Repositorio<>();
    private final Repositorio<Funcion> funciones = new Repositorio<>();
    private final Repositorio<Cliente> clientes = new Repositorio<>();
    private final Repositorio<Reserva> reservas = new Repositorio<>();
    private int ultimoNumeroReserva = 0; //contador de reservas, esta en Cine para guardarse en el archivo: si se cierra el programa, los codigos continuan sin repetirse.

    
    //getters
    public Repositorio<Pelicula> getPeliculas() {
        return peliculas;
    }

    public Repositorio<Sala> getSalas() {
        return salas;
    }

    public Repositorio<Funcion> getFunciones() {
        return funciones;
    }

    public Repositorio<Cliente> getClientes() {
        return clientes;
    }

    public Repositorio<Reserva> getReservas() {
        return reservas;
    }

   
    //metodo para generar el codigo de reserva usando format (de cuatro digitos minimo y si es menor a cuatro se rellena con 0 a la izquierda)
    public String siguienteCodigoReserva() {
        ultimoNumeroReserva++;
        return String.format("C-%04d", ultimoNumeroReserva);
    }
    
}
