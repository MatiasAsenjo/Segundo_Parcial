
package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Maaj
 */
public class Reserva implements Serializable{
    private final String codigoReserva;
    private final Cliente cliente;
    private Funcion funcion;
    private List<Entrada> entradas;
    private double precioTotal;
    private EstadoReserva estado;

    public Reserva(String codigoReserva, Cliente cliente, Funcion funcion, List<Entrada> entradas, double precio) {
        this.codigoReserva = codigoReserva.trim();
        this.cliente = cliente;
        this.funcion = funcion;
        this.precioTotal = CalcularPrecioTotal();
        this.estado = EstadoReserva.CONFIRMADA;
        
        if(entradas != null){
            this.entradas = entradas;
        }else{
            this.entradas = new ArrayList<>();
        }
        
        
    }

    public String getCodigoReserva() {
        return codigoReserva;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public List<Entrada> getEntradas() {
        return entradas;
    }

    public double getPrecioTotal() {
        return precioTotal;
    }

    public EstadoReserva getEstado() {
        return estado;
    }
    
    

    public void setFuncion(Funcion funcion) {
        this.funcion = funcion;
    }

    public void setButacaElegida(List<Entrada> entradas) {
        if(entradas != null){
            this.entradas = entradas;
        }else{
            this.entradas = new ArrayList<>();
        }
    }

    public double CalcularPrecioTotal() {
        double total = 0;
        for (int i = 0; i < this.entradas.size(); i++){
            Entrada entradaActual = this.entradas.get(i);
            if (entradaActual != null){
                total += entradaActual.calcularPrecio();
            
            }
        }
        
        return total;
    }
    
    public void cancelarReserva(){
        this.estado = EstadoReserva.CANCELADA;
    }
    
}
