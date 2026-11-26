package ar.edu.utn.servicio;

import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.Cine;
import ar.edu.utn.modelo.Funcion;
import ar.edu.utn.modelo.Repositorio;
import ar.edu.utn.modelo.Sala;
import java.util.Objects;

/**
 *
 * @author Maaj
 */
public class SalaServicio extends Servicio<Sala>{
    
    private static final int MAX_FILAS = 27; //son 27 debido a que las filas estan de la A a la Z   

    public SalaServicio(Cine cine) {
        super(cine);
    }
    @Override
    protected Repositorio<Sala> getRepositorio() {
        return cine.getSalas();
    }
    
    
    public Sala registrar(int numeroSala, int filas, int columnas) throws NegocioException {
        if (numeroSala <= 0) {
            throw new NegocioException("El numero de sala debe ser mayor a cero.");
        }
        if (filas <= 0 || filas > MAX_FILAS) {
            throw new NegocioException("Las filas deben estar entre 1 y " + MAX_FILAS + ".");
        }
        if (columnas <= 0) {
            throw new NegocioException("Las butacas por fila deben ser mayores a cero.");
        }
        for (Sala existente : cine.getSalas().listar()) {
            if (existente.getNumeroSala() == numeroSala) {
                throw new NegocioException("Ya existe la sala " + numeroSala + ".");
            }
        }
        Sala nueva = new Sala(numeroSala, filas, columnas);
        cine.getSalas().agregar(nueva);
        return nueva;
    }

    public void eliminar(Sala sala) throws NegocioException {
        exigirRegistrado(sala, "Seleccione una sala registrada.");
        for (Funcion f : cine.getFunciones().listar()) {
            if (Objects.equals(f.getSala(), sala)) {
                throw new NegocioException("La sala " + sala.getNumeroSala() + " tiene funciones programadas y no puede eliminarse.");
            }
        }
        cine.getSalas().eliminar(sala);
    }

}
