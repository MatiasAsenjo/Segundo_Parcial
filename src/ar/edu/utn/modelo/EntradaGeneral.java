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
    
    //constructor
    public EntradaGeneral(Butaca butaca) {
        super(butaca);
    }

    //Metodos heredados de su clase padre y definidos para esta clase
    @Override
    public double calcularPrecio(){
        return getPrecioBase();
        
    }
    
    @Override
    public String getNombreTipo() {
        return "General";
    }
   

    
    
    
}
