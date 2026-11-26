/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package ar.edu.utn.prueba;

import ar.edu.utn.modelo.*;
import ar.edu.utn.servicio.*;
import ar.edu.utn.excepcion.*;
import ar.edu.utn.persistencia.ArchivoCine;
import ar.edu.utn.persistencia.DatosPrueba;
import ar.edu.utn.persistencia.ExportadorReservas;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 *
 * @author Maaj
 */
public class PruebaCineConsola {
    public static void main(String[] args) {
        Path archivoPrueba = Path.of("datos", "prueba_cine.dat");
        Path csvPrueba = Path.of("datos", "prueba_reservas.csv");

        ArchivoCine archivoCine = new ArchivoCine(archivoPrueba);
        ExportadorReservas exportador = new ExportadorReservas();

        try {
            
            Files.deleteIfExists(archivoPrueba);
            Files.deleteIfExists(csvPrueba);

            System.out.println("=== 1. CARGA INICIAL (DatosPrueba) ===");
            Cine cine = new Cine();
            DatosPrueba.cargarDatos(cine);
            System.out.println("Peliculas: " + cine.getPeliculas().cantidad());
            System.out.println("Salas: " + cine.getSalas().cantidad());
            System.out.println("Funciones: " + cine.getFunciones().cantidad());
            System.out.println("Reservas iniciales: " + cine.getReservas().cantidad());

            PeliculaServicio peliculaServicio = new PeliculaServicio(cine);
            SalaServicio salaServicio = new SalaServicio(cine);
            FuncionServicio funcionServicio = new FuncionServicio(cine);
            ReservaServicio reservaServicio = new ReservaServicio(cine);

            System.out.println("\n=== 2. REGLAS DE NEGOCIO: FUNCIONES Y SUPERPOSICION ===");
            Sala sala1 = salaServicio.listarTodos().get(0);
            Pelicula p1 = peliculaServicio.listarActivas().get(0);
            LocalDate manana = LocalDate.now().plusDays(1);

            
            try {
                funcionServicio.crearFuncion(p1, sala1, manana.atTime(LocalTime.of(19, 0)), 5000);
                System.out.println("[ERROR] Permitio funcion superpuesta.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo superposicion: " + e.getMessage());
            }

            
            Funcion funcionLibre = funcionServicio.crearFuncion(
                    p1, sala1, manana.atTime(LocalTime.of(14, 0)), 4800);
            System.out.println("[OK] Funcion creada: " + funcionLibre);

            System.out.println("\n=== 3. REGLAS DE NEGOCIO: RESERVAS Y POLIMORFISMO ===");
            Cliente cliente = new Cliente("Valentina Gomez", "33444555");
            Map<Butaca, TipoEntrada> seleccion = new LinkedHashMap<>();
            seleccion.put(new Butaca(2, 1), TipoEntrada.GENERAL);
            seleccion.put(new Butaca(2, 2), TipoEntrada.ESTUDIANTE);

            double estimado = reservaServicio.calcularValorFinal(funcionLibre, seleccion);
            Reserva reservaCreada = reservaServicio.confirmarReserva(cliente, funcionLibre, seleccion);
            imprimirComprobante(reservaCreada, estimado);

            
            try {
                Map<Butaca, TipoEntrada> repetida = new LinkedHashMap<>();
                repetida.put(new Butaca(2, 1), TipoEntrada.GENERAL);
                reservaServicio.confirmarReserva(new Cliente("Otro Cliente", "31222333"), funcionLibre, repetida);
                System.out.println("[ERROR] Permitio reservar butaca ocupada.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo butaca ocupada: " + e.getMessage());
            }

            
            Funcion otraFuncion = funcionServicio.listarTodos().get(1);
            Reserva reservaOtraFuncion = reservaServicio.confirmarReserva(
                    cliente, otraFuncion, Map.of(new Butaca(2, 1), TipoEntrada.GENERAL));
            System.out.println("[OK] Misma ubicacion en otra funcion permitida: " + reservaOtraFuncion.getCodigoReserva());

           
            try {
                Funcion funcionPasada = new Funcion(p1, sala1, LocalDateTime.now().minusHours(2), 4000);
                cine.getFunciones().agregar(funcionPasada);
                reservaServicio.confirmarReserva(cliente, funcionPasada, Map.of(new Butaca(1, 1), TipoEntrada.GENERAL));
                System.out.println("[ERROR] Permitio reservar funcion ya iniciada.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo funcion iniciada: " + e.getMessage());
            }

            System.out.println("\n=== 4. CANCELACION Y LIBERACION DE BUTACAS ===");
            System.out.println("Ocupadas antes de cancelar en " + funcionLibre + ": "
                    + reservaServicio.butacasOcupadas(funcionLibre));
            reservaServicio.cancelarReserva(reservaCreada.getCodigoReserva());
            System.out.println("Estado tras cancelar: " + reservaCreada.getEstado());
            System.out.println("Ocupadas despues de cancelar: "
                    + reservaServicio.butacasOcupadas(funcionLibre));

            
            try {
                reservaServicio.cancelarReserva(reservaCreada.getCodigoReserva());
                System.out.println("[ERROR] Permitio cancelar dos veces.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo doble cancelacion: " + e.getMessage());
            }

            System.out.println("\n=== 5. PERSISTENCIA (GUARDAR, REINICIAR Y RECUPERAR) ===");
            archivoCine.guardar(cine);
            System.out.println("[OK] Guardado en: " + archivoCine.getRutaAbsoluta());

            Cine cineRecuperado = archivoCine.cargar();
            ReservaServicio reservasRecuperadas = new ReservaServicio(cineRecuperado);
            System.out.println("Reservas recuperadas tras reiniciar: " + cineRecuperado.getReservas().cantidad());
            Reserva rRecuperada = reservasRecuperadas.buscarPorCodigo(reservaCreada.getCodigoReserva());
            System.out.println("Reserva " + reservaCreada.getCodigoReserva() + " recuperada con estado: "
                    + (rRecuperada != null ? rRecuperada.getEstado() : "NO ENCONTRADA"));

            System.out.println("\n=== 6. EXPORTACION A CSV ===");
            exportador.exportar(cineRecuperado.getReservas().listar(), csvPrueba);
            List<String> lineasCsv = exportador.leerLineas(csvPrueba);
            System.out.println("[OK] Exportado a: " + csvPrueba.toAbsolutePath());
            for (String linea : lineasCsv) {
                System.out.println("  " + linea);
            }

        } catch (NegocioException e) {
            System.err.println("Error de negocio: " + e.getMessage());
        } catch (PersistenciaException e) {
            System.err.println("Error de persistencia: " + e.getMessage());
        } catch (Exception e) {
            System.err.println("Error inesperado: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void imprimirComprobante(Reserva reserva, double estimado) {
        System.out.println("[OK] Reserva confirmada: " + reserva.getCodigoReserva());
        System.out.println("     Cliente: " + reserva.getCliente());
        System.out.println("     Funcion: " + reserva.getFuncion());
        for (Entrada entrada : reserva.getEntradas()) {
            System.out.println("     - " + entrada.getNombreTipo()
                    + " | Butaca " + entrada.getButaca()
                    + " | Base: $" + entrada.getPrecioBase()
                    + " | Final: $" + entrada.calcularPrecio());
        }
        System.out.println("     Total estimado: $" + estimado + " | Total reserva: $" + reserva.getPrecioTotal());
    }
}
