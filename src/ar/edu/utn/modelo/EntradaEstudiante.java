package ar.edu.utn.modelo;

/**
 *
 * @author Maaj
 */
public class EntradaEstudiante extends Entrada{
    private static final double DESCUENTO_ESTUDIANTE = 0.30;//descuento de la entrada. es static para que pertenezca a la clase y no a cada instancia del la clase

    //constructor
    public EntradaEstudiante(Butaca butaca) {
        super(butaca);
    }
    
    //getter
    public static double getDescuento() {
        return DESCUENTO_ESTUDIANTE;
    }

   
    //metodos heredados, definidos para esta clase
    @Override
    public double calcularPrecio(){
        return getPrecioBase() * (1 - DESCUENTO_ESTUDIANTE);
    }
    
    @Override
    public String getNombreTipo() {
        return "Estudiante";
    }
    
}
