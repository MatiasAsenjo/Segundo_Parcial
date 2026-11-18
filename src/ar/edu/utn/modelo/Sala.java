package ar.edu.utn.modelo;

import java.io.Serializable;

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
    
    
}
