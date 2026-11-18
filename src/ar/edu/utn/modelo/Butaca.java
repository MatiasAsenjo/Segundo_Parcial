/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

import java.io.Serializable;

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

    public String getUbicacion(){
       
    }
    
}
