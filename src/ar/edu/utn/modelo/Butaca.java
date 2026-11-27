package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.Objects;

/**
 *
 * @author Maaj
 */
public class Butaca implements Serializable{
    
    private final int fila;
    private final int columna;
    
    //constructor
    public Butaca(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }
    
    //getters
    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }
    
    
    /*sobreescribi toString para que entrgue un texto de las filas y columnas como en un cine. 
    * O sea, una letra y un numero (ejemplo = A1 para fila 1, coluna 1)*/
    @Override
    public String toString() {
        char letra = (char)('A'  + (fila - 1));
        return letra + String.valueOf(columna);
    }
    
    /*sobreescribi equals pare que verifique si son igules por valor y hashcode lo haga por referencia*/
    @Override
    public boolean equals(Object o) {
        if (this == o)return true;
        if(o == null || getClass() != o.getClass()){ 
            return false;}
        Butaca butaca = (Butaca) o;
        return fila == butaca.fila && columna == butaca.columna;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fila, columna); 
    }

    
    
}
