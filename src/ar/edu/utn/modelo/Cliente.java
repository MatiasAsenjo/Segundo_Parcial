/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 *
 * @author Maaj
 */
public class Cliente implements Serializable{
    private final String nombre;
    private final String dni;

    //constructor
    public Cliente(String nombre, String dni) {
        this.nombre = nombre;
        this.dni = dni;
    }
    
    //getters
    public String getNombre() {
        return nombre;
    }

    public String getDni() {
        return dni;
    }
    
    //usa como criterio el dni para saber si un cliente es el mismo y de esa forma despues usarlo para no registrar el mismo cliente dos veces
    @Override
    public boolean equals(Object o) {
        if (this == o)return true;
        if(o == null || getClass() != o.getClass()){ 
            return false;
        }
        Cliente cliente = (Cliente) o;
        if (this.dni == null || cliente.dni == null){
            return false; 
        }
        return this.dni.trim().equalsIgnoreCase(cliente.dni.trim());
    }

    @Override
    public int hashCode() {
        if (dni == null){
            return 0;
        }
        return Objects.hash(dni.trim().toLowerCase());
    }
    
    @Override
    public String toString() {
        return nombre + " (DNI: " + dni + ")";
    }
    
    
}
