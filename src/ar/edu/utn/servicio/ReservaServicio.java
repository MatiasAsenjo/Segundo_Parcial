package ar.edu.utn.servicio;

import ar.edu.utn.modelo.Butaca;
import ar.edu.utn.modelo.Cliente;
import ar.edu.utn.modelo.Entrada;
import ar.edu.utn.modelo.EstadoReserva;
import ar.edu.utn.modelo.Funcion;
import ar.edu.utn.modelo.Reserva;
import ar.edu.utn.modelo.Sala;
import java.util.*;




/**
 *
 * @author Maaj
 */
public class ReservaServicio {
    
    private final List<Reserva> reservas;

    public ReservaServicio() {
        this.reservas = new ArrayList<>();
         
    }

    public ReservaServicio(List<Reserva> reservasAnteriores) {
        this.reservas = new ArrayList<>();
        if (reservasAnteriores != null){
            for (int i = 0; i < reservasAnteriores.size(); i++){
                Reserva actual = reservasAnteriores.get(i);
                if (actual != null){
                    this.reservas.add(actual);
                }
            }
        
        }
    }
    
    public Reserva crearReserva(String codigoReserva, Cliente cliente, Funcion funcion, List<Entrada> entradas){
        if (codigoReserva == null || codigoReserva.trim().isEmpty()){
            throw new IllegalArgumentException("El codigo de reserva es obligatorio");
        }
        if (cliente == null){
            throw new IllegalArgumentException("Debe existir un cliente.");
        }
        if (funcion == null){
            throw new IllegalArgumentException("Debe seleccionarse una funcion.");
        }
        if (funcion.getSala() == null){
            throw new IllegalArgumentException("Esta funcion no tiene sala asignada");
        }
        if (entradas == null || entradas.isEmpty()){
            throw new IllegalArgumentException("Dede haber al menos una entrada");
        }
        
        for (int i = 0; i < this.reservas.size(); i++){
            Reserva existe = this.reservas.get(i);
            if (existe.getCodigoReserva().equalsIgnoreCase(codigoReserva)){
                throw new IllegalArgumentException("Ya existe una reserva con el mismo codigo");
            }
        return reserva();
        }
    }    
   
       
        
    
    
    
    
    
    
    
}
