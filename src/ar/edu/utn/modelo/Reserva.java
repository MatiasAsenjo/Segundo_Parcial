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
    private double precio;

    public Reserva(String codigoReserva, Cliente cliente, Funcion funcion, List<Butaca> butacaElegida, double precio) {
        this.codigoReserva = codigoReserva;
        this.cliente = cliente;
        this.funcion = funcion;
        this.butacaElegida = butacaElegida;
        this.precio = precio;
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

    public double getPrecio() {
        return precio;
    }

    public void setFuncion(Funcion funcion) {
        this.funcion = funcion;
    }

    public void setButacaElegida(List<Butaca> butacaElegida) {
        this.butacaElegida = butacaElegida;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }
    
    
    
}
