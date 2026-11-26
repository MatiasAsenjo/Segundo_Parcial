/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.persistencia;

import ar.edu.utn.modelo.Cine;
import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.Butaca;
import ar.edu.utn.modelo.Cliente;
import ar.edu.utn.modelo.Funcion;
import ar.edu.utn.modelo.Pelicula;
import ar.edu.utn.modelo.Sala;
import ar.edu.utn.modelo.TipoEntrada;
import ar.edu.utn.servicio.FuncionServicio;
import ar.edu.utn.servicio.PeliculaServicio;
import ar.edu.utn.servicio.ReservaServicio;
import ar.edu.utn.servicio.SalaServicio;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 *
 * @author Maaj
 */
public class DatosPrueba {
    
    public static void cargarDatos(Cine cine) throws NegocioException{
        PeliculaServicio peliculas = new PeliculaServicio(cine);
        SalaServicio salas = new SalaServicio(cine);
        FuncionServicio funciones = new FuncionServicio(cine);
        ReservaServicio reservas = new ReservaServicio(cine);
        
        Sala sala1 = salas.registrar(1, 6, 8);
        Sala sala2 = salas.registrar(2, 5, 6);
        
        Pelicula p1 = peliculas.registrar("Toy Story", 120, true);
        Pelicula p2 = peliculas.registrar("Robocop", 105, true);
        Pelicula p3 = peliculas.registrar("Busqueda Implacable", 95, true);
        
        LocalDate manana = LocalDate.now().plusDays(1);//Mañana
        LocalDate pasadoManana = LocalDate.now().plusDays(2);
        
        Funcion f1 = funciones.crearFuncion(p1, sala1, manana.atTime(LocalTime.of(18, 0)), 5000);
        Funcion f2 = funciones.crearFuncion(p2, sala1, manana.atTime(LocalTime.of(21, 0)), 5000);
        funciones.crearFuncion(p3, sala2, manana.atTime(LocalTime.of(17, 30)), 4500);
        Funcion f4 = funciones.crearFuncion(p1, sala1, manana.atTime(LocalTime.of(18, 0)), 5000);
        funciones.crearFuncion(p2, sala1, pasadoManana.atTime(LocalTime.of(19, 0)), 5500);
        funciones.crearFuncion(p3, sala2, pasadoManana.atTime(LocalTime.of(16, 0)), 4500);
        
        reservas.confirmarReserva(new Cliente("Pablo Perez", "30123456"), f1,
                seleccion(new Butaca(3, 4), TipoEntrada.GENERAL, new Butaca(3, 5), TipoEntrada.ESTUDIANTE));
        reservas.confirmarReserva(new Cliente("Lionel Messi", "28999888"), f2,
                seleccion(new Butaca(3, 4), TipoEntrada.GENERAL));
        reservas.confirmarReserva(new Cliente("Jorge Sampaoli", "35111222"), f4,
                seleccion(new Butaca(1, 1), TipoEntrada.ESTUDIANTE, new Butaca(1, 2), TipoEntrada.ESTUDIANTE,
                        new Butaca(1, 3), TipoEntrada.GENERAL));
        
        
    }
    
    private static Map<Butaca, TipoEntrada> seleccion(Object... pares) {
        Map<Butaca, TipoEntrada> mapa = new LinkedHashMap<>();
        for (int i = 0; i < pares.length; i += 2) {
            mapa.put((Butaca) pares[i], (TipoEntrada) pares[i + 1]);
        }
        return mapa;
    }
            
}
