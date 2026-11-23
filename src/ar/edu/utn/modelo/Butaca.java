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
public class Butaca implements Serializable{
    
    private final int fila;
    private final int columna;
    

    public Butaca(int fila, int columna) {
        this.fila = fila;
        this.columna = columna;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    @Override
    public String toString() {
        char letra = (char)('A'  + (fila - 1));
        return letra + String.valueOf(columna);
    }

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
