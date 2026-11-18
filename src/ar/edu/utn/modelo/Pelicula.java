package ar.edu.utn.modelo;

import java.io.Serializable;

/**
 *
 * @author Maaj
 */
public class Pelicula implements Serializable{
    
    private final String titulo;
    private final int duracion;
    private boolean enCurso;

    public Pelicula(String titulo, int duracion, boolean enCurso) {
        this.titulo = titulo;
        this.duracion = duracion;
        this.enCurso = enCurso;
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

    public void setEnCurso(boolean transmitiendo) {
        this.enCurso = transmitiendo;
    }
    
    
    
    
}
