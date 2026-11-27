package ar.edu.utn.persistencia;

import ar.edu.utn.excepcion.PersistenciaException;
import ar.edu.utn.modelo.Butaca;
import ar.edu.utn.modelo.Entrada;
import ar.edu.utn.modelo.Reserva;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 *
 * @author Maaj
 * 
 * Exporta las reservas del cine a un archivo CSV legible (separado por ';') y permite leer sus lineas.
 * Mantieniendo el formateo y la escritura de archivos fuera del modelo y de la interfaz.
 */
public class ExportadorReservas {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    public static final String ENCABEZADO = "codigo;estado;dni;cliente;pelicula;sala;fecha_funcion;butacas;tipos_entrada;importe_total";

    /*crea las carpetas necesarias si no existen y escribe el encabezado mas una linea CSV
    por cada reserva valida en la ruta indicada.
    */
    public void exportar(List<Reserva> reservas, Path destino) throws PersistenciaException {
        if (reservas == null) {
            throw new IllegalArgumentException("La lista de reservas no puede ser nula");
        }
        if (destino == null) {
            throw new IllegalArgumentException("La ruta de destino no puede ser nula");
        }
        Path rutaAbsoluta = destino.toAbsolutePath();//usar .toAbsolutePath() para sabés exactamente en qué carpeta del disco se va a escribir o leer el archivo.
        try {
            Path carpeta = rutaAbsoluta.getParent();
            if (carpeta != null) {
                Files.createDirectories(carpeta);
            }
            try (BufferedWriter w = Files.newBufferedWriter(rutaAbsoluta, StandardCharsets.UTF_8)) {
                w.write(ENCABEZADO);
                w.newLine();
                for (Reserva r : reservas) {
                    if (r != null) {
                        w.write(formatearLinea(r));
                        w.newLine();
                    }
                }
            }
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo exportar reservas a " + rutaAbsoluta + ": " + e.getMessage(), e);
        }
    }
    
    //lee el archivo de texto línea por línea y devuelve todas las líneas en una lista.
    public List<String> leerLineas(Path origen) throws PersistenciaException {
        if (origen == null) {
            throw new IllegalArgumentException("La ruta de origen no puede ser nula");
        }
        Path rutaAbsoluta = origen.toAbsolutePath();
        List<String> lineas = new ArrayList<>();
        try (BufferedReader reader = Files.newBufferedReader(rutaAbsoluta, StandardCharsets.UTF_8)) {
            String linea;
            while ((linea = reader.readLine()) != null) {
                lineas.add(linea);
            }
            return lineas;
        } catch (IOException e) {
            throw new PersistenciaException("No se pudo leer el archivo en " + rutaAbsoluta + ": " + e.getMessage(), e);
        }
    }
    
    //transforma una Reserva en una fila de texto separada por ; con sus datos principales, butacas, tipos de entrada y total.
    public String formatearLinea(Reserva r) {
        StringBuilder butacas = new StringBuilder();
        StringBuilder tipos = new StringBuilder();
        for (Entrada e : r.getEntradas()) {
            if (e == null) {
                continue;
            }
            Butaca b = e.getButaca();
            if (butacas.length() > 0) {
                butacas.append(' ');
                tipos.append(' ');
            }
            butacas.append(b);
            tipos.append(e.getNombreTipo());
        }
        return String.join(";",
                campo(r.getCodigoReserva()),
                campo(r.getEstado().name()),
                campo(r.getCliente().getDni()),
                campo(r.getCliente().getNombre()),
                campo(r.getFuncion().getPelicula().getTitulo()),
                campo(String.valueOf(r.getFuncion().getSala().getNumeroSala())),
                campo(r.getFuncion().getHorario().format(FECHA)),
                campo(butacas.toString()),
                campo(tipos.toString()),
                String.format(Locale.ROOT, "%.2f", r.getPrecioTotal()));
    }

    
    private String campo(String valor) {
        if (valor == null) {
            return "";
        }
        if (valor.contains(";") || valor.contains("\"") || valor.contains("\n")) {
            return "\"" + valor.replace("\"", "\"\"") + "\"";
        }
        return valor;
    }
}
