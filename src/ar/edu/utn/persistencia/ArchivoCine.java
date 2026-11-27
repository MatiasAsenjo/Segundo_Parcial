package ar.edu.utn.persistencia;

import ar.edu.utn.excepcion.PersistenciaException;
import ar.edu.utn.modelo.Cine;
import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 *
 * @author Maaj
 */
public class ArchivoCine {
    
    // Ruta relativa al proyecto: carpeta 'datos', archivo 'cine.dat'. Se crea sola al guardar.
    public static final Path RUTA_POR_DEFECTO = Path.of("Datos", "cine.dat" );
    
    // Ubicacion del archivo de datos.
    private final Path ruta;
    
    /**
     * Usa la ruta por defecto.
     */
    public ArchivoCine() {
        this.ruta = RUTA_POR_DEFECTO;
    }
    
    /**
     * Permite elegir otra ruta.
     */
    public ArchivoCine(Path ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta no puede ser nula");
        }
        this.ruta = ruta;
    }
    
    //Getter
    public Path getRuta() {
        return ruta;
    }

    public Path getRutaAbsoluta() {
        return ruta.toAbsolutePath();
    }
    
    /**
     * true si el archivo de datos ya existe.
     */
    public boolean existe() {
        return Files.exists(ruta);
    }
    
    /**
     * Lee el Cine desde el archivo. Si no existe, devuelve un Cine vacio. 
     * Si existe pero esta dañado, lanza PersistenciaException sin tocarlo.
     */
    public Cine cargar() throws PersistenciaException {
        Path absoluta = ruta.toAbsolutePath();
        if (!Files.exists(ruta)) {
            return new Cine();
        }
        try {
            if (Files.size(ruta) == 0) {
                return new Cine();
            }
            try (ObjectInputStream in = new ObjectInputStream(new BufferedInputStream(Files.newInputStream(ruta)))) {
                Object leido = in.readObject();
                if (!(leido instanceof Cine)) {
                    throw new PersistenciaException("El archivo " + absoluta + " no contiene un estado de cine valido.");
                }
                return (Cine) leido;
            }
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            throw new PersistenciaException("No se pudo leer el archivo en " + absoluta + ": " + e.getMessage(), e);
        }
    }
    
    
    /**
     * Guarda el estado completo. Escribe en un temporal y luego lo mueve sobre el archivo definitivo, 
     * asi un fallo no destruye los datos anteriores.
     */
    public void guardar(Cine cine) throws PersistenciaException {
        if (cine == null) {
            throw new IllegalArgumentException("El objeto Cine no puede ser nulo");
        }
        Path destino = ruta.toAbsolutePath();
        Path temporal = destino.resolveSibling(destino.getFileName() + ".tmp");
        try {
            if (destino.getParent() != null) {
                Files.createDirectories(destino.getParent());
            }
            try (ObjectOutputStream out = new ObjectOutputStream(new BufferedOutputStream(Files.newOutputStream(temporal)))) {
                out.writeObject(cine);
            }
            try {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (AtomicMoveNotSupportedException e) {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temporal);
            } catch (IOException ignorado) {
                
            }
            throw new PersistenciaException("No se pudo guardar el archivo en " + destino + ": " + e.getMessage(), e);
        }
    }  
}
