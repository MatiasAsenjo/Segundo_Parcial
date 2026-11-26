package ar.edu.utn.servicio;

import ar.edu.utn.modelo.Butaca;
import ar.edu.utn.modelo.Cliente;
import ar.edu.utn.modelo.Entrada;
import ar.edu.utn.modelo.Funcion;
import ar.edu.utn.modelo.Reserva;
import java.util.*;
import ar.edu.utn.excepcion.NegocioException;
import ar.edu.utn.modelo.TipoEntrada;
import ar.edu.utn.modelo.Cine;
import ar.edu.utn.modelo.Repositorio;
import java.time.LocalDateTime;

/**
 *
 * @author Maaj
 */
public class ReservaServicio extends Servicio<Reserva>{
    
    public ReservaServicio(Cine cine) {
        super(cine);
    }  
    
    @Override
    protected Repositorio<Reserva> getRepositorio() {
        return cine.getReservas();
    }

    public Set<Butaca> butacasOcupadas(Funcion funcion) {
        Set<Butaca> ocupadas = new LinkedHashSet<>();
        for (Reserva r : cine.getReservas().listar()) {
            if (r.estadoConfirmado() && Objects.equals(r.getFuncion(), funcion)) {
                ocupadas.addAll(r.getButacas());
            }
        }
        return ocupadas;
    }    
       
    public boolean estaDisponible(Funcion funcion, Butaca butaca) {
        if (funcion == null || funcion.getSala() == null || butaca == null) {
            return false;
        }
        return funcion.getSala().contieneButaca(butaca) && !butacasOcupadas(funcion).contains(butaca);
    } 
    
    public List<Butaca> butacasDisponibles(Funcion funcion) {
        Set<Butaca> ocupadas = butacasOcupadas(funcion);
        List<Butaca> libres = new ArrayList<>();
        for (Butaca b : funcion.getSala().generarButacas()) {
            if (!ocupadas.contains(b)) {
                libres.add(b);
            }
        }
        return libres;
    }
    
    public double calcularValorFinal(Funcion funcion, Map<Butaca, TipoEntrada> seleccion){
        double total = 0;
        
        for (Entrada e : armarEntradas(funcion, seleccion)){
            total += e.calcularPrecio();
        }
        return total;
    }
    
    public Reserva confirmarReserva(Cliente cliente, Funcion funcion, Map<Butaca, TipoEntrada> seleccion) throws NegocioException {
      validarCliente(cliente);
        if (funcion == null || !cine.getFunciones().contiene(funcion)) {
            throw new NegocioException("Debe seleccionar una funcion.");
        }
        if (funcion.yaComenzo(LocalDateTime.now())) {
            throw new NegocioException("La funcion ya comenzo: solo se pueden reservar funciones futuras.");
        }
        if (seleccion == null || seleccion.isEmpty()) {
            throw new NegocioException("Debe seleccionar al menos una butaca.");
        }
        Set<Butaca> ocupadas = butacasOcupadas(funcion);
        for (Map.Entry<Butaca, TipoEntrada> par : seleccion.entrySet()) {
            Butaca butaca = par.getKey();
            if (par.getValue() == null) {
                throw new NegocioException("Elija el tipo de entrada para la butaca " + butaca + ".");
            }
            if (!funcion.getSala().contieneButaca(butaca)) {
                throw new NegocioException("La butaca " + butaca + " no pertenece a la sala " + funcion.getSala().getNumeroSala() + ".");
            }
            if (ocupadas.contains(butaca)) {
                throw new NegocioException("La butaca " + butaca + " ya esta reservada para esta funcion.");
            }
        }
        
        List<Entrada> entradas = armarEntradas(funcion, seleccion);
        Reserva reserva = new Reserva(cine.siguienteCodigoReserva(), cliente, funcion, entradas);
        if (!cine.getClientes().contiene(cliente)) {
            cine.getClientes().agregar(cliente);
        }
        cine.getReservas().agregar(reserva);
        return reserva;
    }
    
    
    
    public Reserva buscarPorCodigo(String codigo) {
        if (codigo == null) {
            return null;
        }
        String c = codigo.trim();
        for (Reserva r : cine.getReservas().listar()) {
            if (r.getCodigoReserva().equalsIgnoreCase(c)) {
                return r;
            }
        }
        return null;
    }
    
    public List<Reserva> buscarPorDni(String dni) {
        String d = "";
        if (dni != null) {
            d = dni.trim();
        }
        List<Reserva> encontradas = new ArrayList<>();
        for (Reserva r : cine.getReservas().listar()) {
            if (r.getCliente().getDni().equalsIgnoreCase(d)) {
                encontradas.add(r);
            }
        }
        return encontradas;
    }
    
    public Reserva cancelarReserva(String codigo) throws NegocioException {
        Reserva reserva = buscarPorCodigo(codigo);
        if (reserva == null) {
            String codigoLimpio = "";
            if (codigo != null) {
                codigoLimpio = codigo.trim();
            }
            throw new NegocioException("No existe una reserva con el codigo " + codigoLimpio + ".");
        }
        reserva.cancelarReserva();
        return reserva;
    }
    
    

    private List<Entrada> armarEntradas(Funcion funcion, Map<Butaca, TipoEntrada> seleccion) {
        List<Entrada> entradas = new ArrayList<>();
        for (Map.Entry<Butaca, TipoEntrada> par : seleccion.entrySet()) {
            entradas.add(par.getValue().crear(par.getKey(), funcion.getPrecio()));
        }
        return entradas;
    }

    private void validarCliente(Cliente cliente) throws NegocioException {
        if (cliente == null || cliente.getNombre() == null || cliente.getNombre().isEmpty()) {
            throw new NegocioException("El nombre del cliente es obligatorio.");
        }
        String dni = cliente.getDni();
        if (!esDniValido(cliente.getDni())) {
            throw new NegocioException("El DNI debe tener entre 7 y 9 digitos (solo numeros).");
        }
    }
    
    private boolean esDniValido(String dni) {
        if (dni == null || dni.length() < 7 || dni.length() > 9) {
            return false;
        }
        for (int i = 0; i < dni.length(); i++) {
            char c = dni.charAt(i);
            if (c < '0' || c > '9') {
                return false;
            }
        }
        return true;
    }
}
