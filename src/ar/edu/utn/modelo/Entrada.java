package ar.edu.utn.modelo;

import java.io.Serializable;

/**
 *
 * @author Maaj
 */
public abstract class Entrada implements Serializable{
    
    public static final double PRECIO_BASE = 5000;
    
    private Butaca butaca;
    private double precioBase;

    //Constructor
    public Entrada(Butaca butaca) {
        if (butaca == null){
            throw new IllegalArgumentException("Se debe elegir una butaca");
        }
        
        if (precioBase < 0){
            throw new IllegalArgumentException("El precio no puede ser negativo");
        }
        
        this.butaca = butaca;
        this.precioBase = PRECIO_BASE;
    }

    //getters y setters
    public Butaca getButaca() {
        return butaca;
    }

    public double getPrecioBase() {
        return precioBase;
    }

    public void setButaca(Butaca butaca) {
        this.butaca = butaca;
    }

    
    //metodos abstractos para que hereden las clases hijas y lo definan por si mismo
    public abstract double calcularPrecio();
    
    public abstract String getNombreTipo();
   
}
