package ar.edu.utn.modelo;

import java.io.Serializable;

/**
 *
 * @author Maaj
 */
public class Pelicula implements Serializable{
    
    private String titulo;
    private int duracion;
    private boolean enCurso;
    private boolean disponible;

    public Pelicula(String titulo, int duracion, boolean enCurso) {
        this.titulo = titulo;
        this.duracion = duracion;
        this.enCurso = enCurso;
        this.disponible = true;
    }

    public String getTitulo() {
        return titulo;
    }

    public int getDuracion() {
        return duracion;
    }

    public boolean isEnCurso() {
        return enCurso;
    }

    public boolean isDisponible() {
        return disponible;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public void setDuracion(int duracion) {
        this.duracion = duracion;
    }
    
    

    public void setEnCurso(boolean transmitiendo) {
        this.enCurso = transmitiendo;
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
