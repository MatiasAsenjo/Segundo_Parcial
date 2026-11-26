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
    
    public static final Path RUTA_POR_DEFECTO = Path.of("Datos", "cine.dat" );
    
    private final Path ruta;

    public ArchivoCine() {
        this.ruta = RUTA_POR_DEFECTO;
    }
    
    public ArchivoCine(Path ruta) {
        if (ruta == null) {
            throw new IllegalArgumentException("La ruta no puede ser nula");
        }
        this.ruta = ruta;
    }

    public Path getRuta() {
        return ruta;
    }

    public Path getRutaAbsoluta() {
        return ruta.toAbsolutePath();
    }

    public boolean existe() {
        return Files.exists(ruta);
    }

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
