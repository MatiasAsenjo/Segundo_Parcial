 package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Maaj
 */
public class Sala implements Serializable{
    private final int numeroSala;
    private int filas;
    private int columnas;

    public Sala(int numeroSala, int filas, int columnas) {
        this.numeroSala = numeroSala;
        this.filas = filas;
        this.columnas = columnas;
    }

    public int getNumeroSala() {
        return numeroSala;
    }

    public int getFilas() {
        return filas;
    }

    public int getColumnas() {
        return columnas;
    }
    
    public boolean contieneButaca(Butaca butaca){
        if (butaca == null){
            return false;
        }
        return butaca.getFila() >= 1 && butaca.getFila() <= this.filas && 
               butaca.getColumna() >= 1 && butaca.getColumna() <= this.columnas;
    }
    
    public List<Butaca> generarButacas() {
        List<Butaca> butacas = new ArrayList<>();
        for (int f = 1; f <= filas; f++) {
            for (int c = 1; c <= columnas; c++) {
                butacas.add(new Butaca(f, c));
            }
        }
        return butacas;
    }
    
    @Override
    public String toString() {
        return "Sala " + numeroSala + " (" + filas + "x" + columnas + ")";
    }
}
