package ar.edu.utn.servicio;

import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.Cine;
import ar.edu.utn.modelo.Pelicula;
import ar.edu.utn.modelo.Repositorio;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author Maaj
 */
public class PeliculaServicio extends Servicio<Pelicula>{

    public PeliculaServicio(Cine cine) {
        super(cine);
    }
    
    /**
     * Indica al padre que este servicio trabaja con el repositorio de peliculas.
     */
    @Override
    protected Repositorio<Pelicula> getRepositorio() {
        return cine.getPeliculas();
    }
    
    //Registra una pelicula nueva (activa) si los datos son validos y el titulo no existe.
    public Pelicula registrar(String titulo, int duracion) throws NegocioException {
        validar(titulo, duracion);
        if (existeTitulo(titulo, null)) {
            throw new NegocioException("Ya existe una pelicula con el titulo \"" + titulo.trim() + "\".");
        }
        Pelicula nueva = new Pelicula(titulo.trim(), duracion);
        cine.getPeliculas().agregar(nueva);
        return nueva;
    }
    
    //medifica los valores de la peliculas registrada
    public void modificar(Pelicula pelicula, String titulo, int duracion, boolean disponble) throws NegocioException {
        exigirRegistrado(pelicula, "Seleccione una pelicula registrada.");
        validar(titulo, duracion);
        if (existeTitulo(titulo, pelicula)) {
            throw new NegocioException("Ya existe otra pelicula con el titulo \"" + titulo.trim() + "\".");
        }
        pelicula.setTitulo(titulo.trim());
        pelicula.setDuracion(duracion);
        pelicula.setDisponible(disponble);
    }
    
    //metodos auxiliares 
    private void validar(String titulo, int duracion) throws NegocioException {
        if (titulo == null || titulo.trim().isEmpty()) {
            throw new NegocioException("El titulo de la pelicula es obligatorio.");
        }
        if (duracion <= 0) {
            throw new NegocioException("La duracion debe ser mayor a cero minutos.");
        }
    }

    private boolean existeTitulo(String titulo, Pelicula excepto) {
        for (Pelicula p : cine.getPeliculas().listar()) {
            if (p != excepto && p.getTitulo().equalsIgnoreCase(titulo.trim())) {
                return true;
            }
        }
        return false;
    }
    
    //manejan la disponibilidad de la pelicula 
    public void desactivar(Pelicula pelicula) throws NegocioException {
        exigirRegistrado(pelicula, "Seleccione una pelicula registrada.");
        pelicula.setDisponible(false);
    }

    public void reactivar(Pelicula pelicula) throws NegocioException {
        exigirRegistrado(pelicula, "Seleccione una pelicula registrada.");
        pelicula.setDisponible(true);
    }


    public List<Pelicula> listarActivas() {
        List<Pelicula> activas = new ArrayList<>();
        for (Pelicula p : cine.getPeliculas().listar()) {
            if (p.isDisponible()) {
                activas.add(p);
            }
        }
        return activas;
    }
}
