/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.List;

/**
 *
 * @author Maaj
 */
public class Reserva implements Serializable{
    private final String codigoReserva;
    private final Cliente cliente;
    private Funcion funcion;
    private List<Butaca> butacaElegida;
    private double precioTotal;
    private EstadoReserva estado;

    public Reserva(String codigoReserva, Cliente cliente, Funcion funcion, List<Butaca> butacaElegida, double precio) {
        this.codigoReserva = codigoReserva;
        this.cliente = cliente;
        this.funcion = funcion;
        this.precioTotal = precio;
        this.estado = EstadoReserva.CONFIRMADA;
        this.butacaElegida = butacaElegida;
        
        if (butacaElegida != null){
            for (int i = 0; i < butacaElegida.size(); i++){
                
                Butaca butacaActual = butacaElegida.get(i);
                if (butacaActual != null){
                    this.butacaElegida.add(butacaActual);
                }
            }
      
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

    public List<Butaca> getButacaElegida() {
        return butacaElegida;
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

    public void setButacaElegida(List<Butaca> butacaElegida) {
        if (butacaElegida != null){
            for (int i = 0; i < butacaElegida.size(); i++){
                
                Butaca butacaActual = butacaElegida.get(i);
                if (butacaActual != null){
                    this.butacaElegida.add(butacaActual);
                }
            }
        }
    }

    public void setPrecioTotal(double precioTotal) {
        this.precioTotal = precioTotal;
    }
    
    public void cancelarReserva(){
        this.estado = EstadoReserva.CANCELADA;
    }
    
}
