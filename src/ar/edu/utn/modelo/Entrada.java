package ar.edu.utn.modelo;

import java.io.Serializable;

/**
 *
 * @author Maaj
 */
public abstract class Entrada implements Serializable{
    private final Butaca butaca;
    private final double precioBase;

    public Entrada(Butaca butaca, double precioBase) {
        if (butaca == null){
            throw new IllegalArgumentException("Se debe elegir una butaca");
        }
        
        if (precioBase < 0){
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        
        this.butaca = butaca;
        this.precioBase = precioBase;
    }

    
    
    
    public Butaca getButaca() {
        return butaca;
    }

    public double getPrecioBase() {
        return precioBase;
    }
    
    public abstract double calcularPrecio();
    
    public abstract String getNombreTipo();
   
}
