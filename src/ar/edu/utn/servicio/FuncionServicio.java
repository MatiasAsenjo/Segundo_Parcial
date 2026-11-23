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


/**
 *
 * @author Maaj
 */
public class FuncionServicio {
    
    private final List<Funcion> funciones;

    public FuncionServicio() {
        this.funciones = new ArrayList<>();
    }

    public FuncionServicio(List<Funcion> funcionesIniciales) {
        this.funciones = new ArrayList<>();
        if (funcionesIniciales != null) {
            for (int i = 0; i < funcionesIniciales.size(); i++) {
                Funcion actual = funcionesIniciales.get(i);
                if (actual != null) {
                    this.funciones.add(actual);
                }
            }
        }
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
        validarSalaYHorario(sala, inicioNueva, finNueva);

        for (int i = 0; i < this.funciones.size(); i++) {
            Funcion actual = this.funciones.get(i);
            if (mismaSala(actual.getSala(), sala) && actual.getHorario() != null && actual.getPelicula() != null) {
                LocalDateTime inicioExistente = actual.getHorario();
                LocalDateTime finExistente = calcularHorarioFin(actual);

                boolean seSuperponen = inicioNueva.isBefore(finExistente) && finNueva.isAfter(inicioExistente);
                if (seSuperponen) {
                    return true;
                }
            }
        }
        return false;
    }

    public Funcion crearFuncion(Pelicula pelicula, Sala sala, LocalDateTime horario, double precio) {
        if (pelicula == null) {
            throw new IllegalArgumentException("Debe seleccionar una pelicula.");
        }
        if (sala == null) {
            throw new IllegalArgumentException("Debe seleccionar una sala.");
        }
        if (horario == null) {
            throw new IllegalArgumentException("Debe indicar un horario.");
        }
        if (precio < 0) {
            throw new IllegalArgumentException("El precio de la funcion no puede ser negativo.");
        }

        LocalDateTime finNueva = calcularHorarioFin(horario, pelicula);
        validarSalaYHorario(sala, horario, finNueva);

        if (haySuperposicion(sala, horario, finNueva)) {
            throw new IllegalStateException("La sala " + sala.getNumeroSala() + " ya tiene una funcion en ese rango horario.");
        }

        Funcion nueva = new Funcion(pelicula, sala, horario, precio);
        this.funciones.add(nueva);
        return nueva;
    }

    public boolean eliminarFuncion(Funcion funcion) {
        if (funcion == null) {
            return false;
        }
        return this.funciones.remove(funcion);
    }

    public List<Funcion> listarTodas() {
        return new ArrayList<>(this.funciones);
    }

    public List<Funcion> buscarPorSala(Sala sala) {
        List<Funcion> encontradas = new ArrayList<>();
        if (sala == null) {
            return encontradas;
        }
        for (int i = 0; i < this.funciones.size(); i++) {
            Funcion actual = this.funciones.get(i);
            if (mismaSala(actual.getSala(), sala)) {
                encontradas.add(actual);
            }
        }
        return encontradas;
    }

    public List<Funcion> buscarPorFecha(LocalDate fecha) {
        List<Funcion> encontradas = new ArrayList<>();
        if (fecha == null) {
            return encontradas;
        }
        for (int i = 0; i < this.funciones.size(); i++) {
            Funcion actual = this.funciones.get(i);
            if (actual.getHorario() != null && actual.getHorario().toLocalDate().equals(fecha)) {
                encontradas.add(actual);
            }
        }
        return encontradas;
    }

    public List<Funcion> ordenarPorHorarioAscendente() {
        List<Funcion> ordenadas = new ArrayList<>(this.funciones);
        Collections.sort(ordenadas, new Comparator<Funcion>() {
            @Override
            public int compare(Funcion funcion1, Funcion funcion2) {
                if (funcion1.getHorario() == null && funcion2.getHorario() == null) {
                    return 0;
                }
                if (funcion1.getHorario() == null) {
                    return 1;
                }
                if (funcion2.getHorario() == null) {
                    return -1;
                }
                return funcion1.getHorario().compareTo(funcion2.getHorario());
            }
        });
        return ordenadas;
    }

    private boolean mismaSala(Sala sala1, Sala sala2) {
        if (sala1 == null || sala2 == null) {
            return false;
        }
        return sala1.getNumeroSala() == sala2.getNumeroSala();
    }

    private void validarSalaYHorario(Sala sala, LocalDateTime inicio, LocalDateTime fin) {
        if (sala == null) {
            throw new IllegalArgumentException("La sala no puede ser nula.");
        }
        if (inicio == null || fin == null) {
            throw new IllegalArgumentException("Los horarios de inicio y fin son obligatorios.");
        }
        if (!fin.isAfter(inicio)) {
            throw new IllegalArgumentException("El horario de finalizacion debe ser posterior al de inicio.");
        }
    }
}
