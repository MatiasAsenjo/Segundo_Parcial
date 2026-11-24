/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

/**
 *
 * @author Maaj
 */
public class EntradaGeneral extends Entrada{

    public EntradaGeneral(Butaca butaca, double precioBase) {
        super(butaca, precioBase);
    }

    
    @Override
    public double calcularPrecio(){
        return getPrecioBase();
        
    }
    
    @Override
    public String toString() {
        return "Entrada General (" + getButaca() + ") - $" + calcularPrecio();
    }

    
    
    
}
