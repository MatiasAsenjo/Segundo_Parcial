/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

/**
 *
 * @author Maaj
 */
public class EntradaEstudiante extends Entrada{
    private static final double DESCUENTO_ESTUDIANTE = 0.30;

    public EntradaEstudiante(Butaca butaca, double precioBase) {
        super(butaca, precioBase);
    }

    public static double getDESCUENTO_ESTUDIANTE() {
        return DESCUENTO_ESTUDIANTE;
    }

   
    
    @Override
    public double calcularPrecio(){
        return getPrecioBase() * (1 - DESCUENTO_ESTUDIANTE);
    }
    
    @Override
    public String toString() {
        return "Entrada Estudiante (" + getButaca() + ") - $" + calcularPrecio();
    }
}
