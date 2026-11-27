
package ar.edu.utn.modelo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;
import ar.edu.utn.excepcion.NegocioException;
/**
 *
 * @author Maaj
 */
public class Reserva implements Serializable{
    private final String codigoReserva;
    private final Cliente cliente;
    private Funcion funcion;
    private List<Entrada> entradas;
    private double precioTotal;
    private EstadoReserva estado;
    private final LocalDateTime fechaCreacion;
     
    public Reserva(String codigoReserva, Cliente cliente, Funcion funcion, List<Entrada> entradas) {
        if (codigoReserva == null || codigoReserva.trim().isEmpty()) {
            throw new IllegalArgumentException("El codigo de reserva es obligatorio");
        }
        if (cliente == null || funcion == null) {
            throw new IllegalArgumentException("La reserva necesita cliente y funcion");
        }
        this.codigoReserva = codigoReserva.trim();
        this.cliente = cliente;
        this.funcion = funcion;
        
        if (entradas == null) {
            this.entradas = new ArrayList<>();
        } else {
            this.entradas = new ArrayList<>(entradas);
        }
        this.precioTotal = calcularPrecioTotal();
        this.fechaCreacion = LocalDateTime.now();
        this.estado = EstadoReserva.CONFIRMADA;
        
    }
    
    //getters y setters
    public String getCodigoReserva() {
        return codigoReserva;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public Funcion getFuncion() {
        return funcion;
    }

    public List<Entrada> getEntradas() {
        return entradas;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
    
    
    public double getPrecioTotal() {
        return precioTotal;
    }

    public EstadoReserva getEstado() {
        return estado;
    }
       
    public boolean estadoConfirmado() {
        return estado == EstadoReserva.CONFIRMADA;
    }
    
    public void setFuncion(Funcion funcion) {
        this.funcion = funcion;
    }
    
    //pone en una lista las butacas de la reserva 
    public List<Butaca> getButacas() {
        List<Butaca> butacas = new ArrayList<>();
        for (Entrada e : entradas) {
            butacas.add(e.getButaca());
        }
        return butacas;
    }
    
    private double calcularPrecioTotal() {
        double total = 0;
        for (Entrada entrada : entradas) {
            total += entrada.calcularPrecio();
        }
        return total;
    }
    //pcambia el esto de reserva a cancelado y lanza un NegocioExceptioon si ya esta cancelada
    public void cancelarReserva() throws NegocioException{
        if (estado == EstadoReserva.CANCELADA) {
            throw new NegocioException("La reserva " + codigoReserva + " ya estaba cancelada.");
        }
        this.estado = EstadoReserva.CANCELADA;
    }
    
    @Override
    public String toString() {
        return codigoReserva + " - " + cliente.getNombre() + " - " + funcion + " - " + estado;
    }
    
}