package ar.edu.utn.modelo;

import java.io.Serializable;

/**
 *
 * @author Maaj
 */
public class Pelicula implements Serializable{
    
    private String titulo;
    private int duracion;
    private boolean disponible;
    
    //Constructor
    public Pelicula(String titulo, int duracion) {
        this.titulo = titulo;
        this.duracion = duracion;
        this.disponible = true; //deje disponible en true pensando que una pelicula recien ingresada estaria disponible en cartelera
    }
    
    //getters
    public String getTitulo() {
        return titulo;
    }

    public int getDuracion() {
        return duracion;
    }


    public boolean isDisponible() {
        return disponible;
    }
    
    //setters
    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }
    

    public void setDisponible(boolean disponible) {
        this.disponible = disponible;
    }
    
    @Override
    public String toString() {
        String texto = titulo + " (" + duracion + " min)";
        if (!disponible) {
            texto = texto + " [inactiva]";
        }
        return texto;
    }
    
    
}
