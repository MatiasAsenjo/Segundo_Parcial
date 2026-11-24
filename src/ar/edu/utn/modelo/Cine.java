
package ar.edu.utn.modelo;

import java.io.Serializable;


/**
 *
 * @author Maaj
 */
public class Cine implements Serializable {
    
    private final Repositorio<Pelicula> peliculas = new Repositorio<>();
    private final Repositorio<Sala> salas = new Repositorio<>();
    private final Repositorio<Funcion> funciones = new Repositorio<>();
    private final Repositorio<Cliente> clientes = new Repositorio<>();
    private final Repositorio<Reserva> reservas = new Repositorio<>();
    private int ultimoNumeroReserva = 0;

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

    public int getUltimoNumeroReserva() {
        return ultimoNumeroReserva;
    }
    
    public String siguienteCodigoReserva() {
        ultimoNumeroReserva++;
        return String.format("C-%04d", ultimoNumeroReserva);
    }
    
}
