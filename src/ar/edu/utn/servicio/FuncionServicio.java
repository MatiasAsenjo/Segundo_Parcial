package ar.edu.utn.servicio;


import ar.edu.utn.modelo.Funcion;
import java.time.LocalDateTime;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import ar.edu.utn.modelo.Sala;
import ar.edu.utn.modelo.Pelicula;
import java.util.Collections;
import java.util.Comparator;
import ar.edu.utn.modelo.Cine;
import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.Repositorio;
import java.util.Objects;

/**
 *
 * @author Maaj
 */
public class FuncionServicio extends Servicio<Funcion>{
    
    public FuncionServicio(Cine cine) {
        super(cine);
    }

    public LocalDateTime calcularHorarioFin(Funcion funcion) {
        if (funcion == null) {
            throw new IllegalArgumentException("La funcion no puede ser nula.");
        }
        return calcularHorarioFin(funcion.getHorario(), funcion.getPelicula());
    }

    public LocalDateTime calcularHorarioFin(LocalDateTime inicio, Pelicula pelicula) {
        if (inicio == null) {
            throw new IllegalArgumentException("El horario de inicio no puede ser nulo.");
        }
        if (pelicula == null) {
            throw new IllegalArgumentException("La pelicula no puede ser nula.");
        }
        if (pelicula.getDuracion() <= 0) {
            throw new IllegalArgumentException("La duracion de la pelicula debe ser mayor a cero.");
        }
        return inicio.plusMinutes(pelicula.getDuracion());
    }

    public boolean haySuperposicion(Sala sala, LocalDateTime inicioNueva, LocalDateTime finNueva) {
        for (Funcion actual : cine.getFunciones().listar()) {
            if (Objects.equals(actual.getSala(), sala)) {
                LocalDateTime inicioExistente = actual.getHorario();
                LocalDateTime finExistente = calcularHorarioFin(actual);
                if (inicioNueva.isBefore(finExistente) && finNueva.isAfter(inicioExistente)) {
                    return true;
                }
            }
        }
        return false;
    }

    public Funcion crearFuncion(Pelicula pelicula, Sala sala, LocalDateTime horario, double precio) throws NegocioException {
        if (pelicula == null || !cine.getPeliculas().contiene(pelicula)) {
            throw new NegocioException("Debe seleccionar una pelicula registrada.");
        }
        if (!pelicula.isDisponible()) {
            throw new NegocioException("La pelicula \"" + pelicula.getTitulo() + "\" esta dada de baja.");
        }
        if (sala == null || !cine.getSalas().contiene(sala)) {
            throw new NegocioException("Debe seleccionar una sala registrada.");
        }
        if (horario == null) {
            throw new NegocioException("Debe indicar fecha y horario.");
        }
        validarPrecio(precio);

        LocalDateTime fin = calcularHorarioFin(horario, pelicula);
        if (haySuperposicion(sala, horario, fin)) {
            throw new NegocioException("La sala " + sala.getNumeroSala() + " ya tiene una funcion en ese rango horario.");
        }
        Funcion nueva = new Funcion(pelicula, sala, horario, precio);
        cine.getFunciones().agregar(nueva);
        return nueva;
    }
    
    @Override
    protected Repositorio<Funcion> getRepositorio() {
        return cine.getFunciones();
    }
    
    @Override
    public List<Funcion> listarTodos() {
        return ordenar(super.listarTodos());
    }
    
    
    public List<Funcion> buscarPorSala(Sala sala) {
        List<Funcion> encontradas = new ArrayList<>();
        for (Funcion f : cine.getFunciones().listar()) {
            if (Objects.equals(f.getSala(), sala)) {
                encontradas.add(f);
            }
        }
        return ordenar(encontradas);
    }

    public List<Funcion> buscarPorFecha(LocalDate fecha) {
        List<Funcion> encontradas = new ArrayList<>();
        if (fecha == null) {
            return encontradas;
        }
        for (Funcion f : cine.getFunciones().listar()) {
            if (f.getHorario().toLocalDate().equals(fecha)) {
                encontradas.add(f);
            }
        }
        return ordenar(encontradas);
    }
    
    public List<Funcion> buscarPorPelicula(String texto) {
        String t = "";
        if (texto != null) {
            t = texto.trim().toLowerCase();
        }
        List<Funcion> encontradas = new ArrayList<>();
        for (Funcion f : cine.getFunciones().listar()) {
            if (f.getPelicula().getTitulo().toLowerCase().contains(t)) {
                encontradas.add(f);
            }
        }
        return ordenar(encontradas);
    }
    
    public List<Funcion> listarProximas() {
        LocalDateTime ahora = LocalDateTime.now();
        List<Funcion> proximas = new ArrayList<>();
        for (Funcion f : cine.getFunciones().listar()) {
            if (!f.yaComenzo(ahora)) {
                proximas.add(f);
            }
        }
        return ordenar(proximas);
    }
    
    private List<Funcion> ordenar(List<Funcion> lista) {
        Collections.sort(lista, new Comparator<Funcion>() {
            @Override
            public int compare(Funcion a, Funcion b) {
                return a.getHorario().compareTo(b.getHorario());
            }
        });
        return lista;
    }
    
    
    private void validarPrecio(double precio) throws NegocioException {
        if (Double.isNaN(precio) || precio < 0) {
            throw new NegocioException("El precio de la funcion no puede ser negativo.");
        }
    }
    
}
