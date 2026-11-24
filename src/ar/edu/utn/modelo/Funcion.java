/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 *
 * @author Maaj
 */
public class Funcion implements Serializable{
    private Pelicula pelicula;
    private Sala sala;
    private LocalDateTime horario;
    private double precio;

    public Funcion(Pelicula pelicula, Sala sala, LocalDateTime horario, double precio) {
        this.pelicula = pelicula;
        this.sala = sala;
        this.horario = horario;
        this.precio = precio;
    }

    public Pelicula getPelicula() {
        return pelicula;
    }

    public Sala getSala() {
        return sala;
    }

    public LocalDateTime getHorario() {
        return horario;
    }
    
    public LocalDateTime getHorarioFin() {
        return horario.plusMinutes(pelicula.getDuracion());
    }
    public double getPrecio() {
        return precio;
    }

    public void setPelicula(Pelicula pelicula) {
        this.pelicula = pelicula;
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public void setHorario(LocalDateTime horario) {
        this.horario = horario;
    }

    public void setPrecio(double precio) {
        this.precio = precio;
    }
    
    public boolean yaComenzo(LocalDateTime ahora) {
        return !horario.isAfter(ahora);
    }
    
}
