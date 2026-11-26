/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 * @author Maaj
 */
public class Funcion implements Serializable, Comparable<Funcion>{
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

    public void setPrecio(double precio) {
        this.precio = precio;
    }
    
    public boolean yaComenzo(LocalDateTime ahora) {
        return !horario.isAfter(ahora);
    }
    
    @Override
    public int compareTo(Funcion otra) {
        return this.horario.compareTo(otra.horario);
    }
    
    @Override
    public String toString() {
        return pelicula.getTitulo() + " - Sala: " + sala.getNumeroSala();
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Funcion otra = (Funcion) o;
        if (horario == null || otra.horario == null || sala == null || otra.sala == null) {
            return false;
        }
        return horario.equals(otra.horario) && sala.equals(otra.sala);
    }

    @Override
    public int hashCode() {
        if (horario == null || sala == null) {
            return 0;
        }
        return Objects.hash(horario, sala);
    }
}
