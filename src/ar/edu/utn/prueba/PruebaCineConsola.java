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
import java.util.ArrayList;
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
        List<String> informeIncidencias = new ArrayList<>();

        try {
            Files.deleteIfExists(archivoPrueba);
            Files.deleteIfExists(csvPrueba);
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Limpieza inicial de archivos",
                    "Archivos: " + archivoPrueba + " / " + csvPrueba,
                    "No se pudieron borrar archivos previos: " + e.getMessage());
        }

        System.out.println("=== 1. CARGA INICIAL (DatosPrueba) ===");
        Cine cine = new Cine();
        try {
            DatosPrueba.cargarDatos(cine);
            System.out.println("Peliculas: " + cine.getPeliculas().cantidad());
            System.out.println("Salas: " + cine.getSalas().cantidad());
            System.out.println("Funciones: " + cine.getFunciones().cantidad());
            System.out.println("Reservas iniciales: " + cine.getReservas().cantidad());
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Carga inicial de datos",
                    "DatosPrueba",
                    "Fallo al cargar datos iniciales: " + e.getMessage());
        }

        PeliculaServicio peliculaServicio = new PeliculaServicio(cine);
        SalaServicio salaServicio = new SalaServicio(cine);
        FuncionServicio funcionServicio = new FuncionServicio(cine);
        ReservaServicio reservaServicio = new ReservaServicio(cine);

        System.out.println("\n=== 2. REGLAS DE NEGOCIO: FUNCIONES Y SUPERPOSICION ===");
        Sala sala1 = null;
        Pelicula p1 = null;
        if (!salaServicio.listarTodos().isEmpty()) {
            sala1 = salaServicio.listarTodos().get(0);
        }
        if (!peliculaServicio.listarActivas().isEmpty()) {
            p1 = peliculaServicio.listarActivas().get(0);
        }

        LocalDate manana = LocalDate.now().plusDays(1);
        LocalDateTime horarioSuperpuesto = manana.atTime(LocalTime.of(19, 0));

        // Intento de funcion superpuesta (misma sala y horario)
        try {
            funcionServicio.crearFuncion(p1, sala1, horarioSuperpuesto, 5000);
            registrarAviso(informeIncidencias, "Validacion superposicion de funcion",
                    "Sala: " + sala1 + " | Pelicula: " + p1 + " | Horario: " + horarioSuperpuesto,
                    "Se permitio crear una funcion superpuesta cuando debia rechazarse.");
        } catch (NegocioException e) {
            System.out.println("[OK] Rechazo superposicion: " + e.getMessage());
            registrarAviso(informeIncidencias, "Intento de funcion superpuesta",
                    "Sala: " + sala1 + " | Pelicula: " + p1 + " | Horario: " + horarioSuperpuesto,
                    "Rechazado por regla de negocio: " + e.getMessage());
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Creacion de funcion superpuesta",
                    "Sala: " + sala1 + " | Pelicula: " + p1 + " | Horario: " + horarioSuperpuesto,
                    "Error inesperado: " + e.getMessage());
        }

        // Creacion de funcion en horario libre
        Funcion funcionLibre = null;
        LocalDateTime horarioLibre = manana.atTime(LocalTime.of(14, 0));
        try {
            funcionLibre = funcionServicio.crearFuncion(p1, sala1, horarioLibre, 4800);
            System.out.println("[OK] Funcion creada: " + funcionLibre);
        } catch (NegocioException e) {
            registrarAviso(informeIncidencias, "Creacion de funcion en horario libre",
                    "Sala: " + sala1 + " | Pelicula: " + p1 + " | Horario: " + horarioLibre + " | Precio: 4800",
                    "No se pudo crear la funcion: " + e.getMessage());
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Creacion de funcion en horario libre",
                    "Sala: " + sala1 + " | Pelicula: " + p1 + " | Horario: " + horarioLibre,
                    "Error inesperado: " + e.getMessage());
        }

        System.out.println("\n=== 3. REGLAS DE NEGOCIO: RESERVAS Y POLIMORFISMO ===");
        Cliente cliente = new Cliente("Valentina Gomez", "33444555");
        Map<Butaca, TipoEntrada> seleccion = new LinkedHashMap<>();
        seleccion.put(new Butaca(2, 1), TipoEntrada.GENERAL);
        seleccion.put(new Butaca(2, 2), TipoEntrada.ESTUDIANTE);

        Reserva reservaCreada = null;
        if (funcionLibre != null) {
            try {
                double estimado = reservaServicio.calcularValorFinal(funcionLibre, seleccion);
                reservaCreada = reservaServicio.confirmarReserva(cliente, funcionLibre, seleccion);
                imprimirComprobante(reservaCreada, estimado);
            } catch (NegocioException e) {
                registrarAviso(informeIncidencias, "Confirmacion de reserva",
                        "Cliente: " + cliente + " | Funcion: " + funcionLibre + " | Butacas: " + seleccion.keySet(),
                        "Rechazada por regla de negocio: " + e.getMessage());
            } catch (Exception e) {
                registrarAviso(informeIncidencias, "Confirmacion de reserva",
                        "Cliente: " + cliente + " | Funcion: " + funcionLibre,
                        "Error inesperado al reservar: " + e.getMessage());
            }

            // Intento de reservar butaca ya ocupada
            Map<Butaca, TipoEntrada> repetida = new LinkedHashMap<>();
            repetida.put(new Butaca(2, 1), TipoEntrada.GENERAL);
            try {
                reservaServicio.confirmarReserva(new Cliente("Otro Cliente", "31222333"), funcionLibre, repetida);
                registrarAviso(informeIncidencias, "Validacion butaca ocupada",
                        "Funcion: " + funcionLibre + " | Butaca: " + new Butaca(2, 1),
                        "Se permitio reservar una butaca ocupada cuando debia rechazarse.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo butaca ocupada: " + e.getMessage());
                registrarAviso(informeIncidencias, "Intento sobre butaca ocupada",
                        "Funcion: " + funcionLibre + " | Butaca: " + new Butaca(2, 1),
                        "Rechazado por regla de negocio: " + e.getMessage());
            } catch (Exception e) {
                registrarAviso(informeIncidencias, "Intento sobre butaca ocupada",
                        "Funcion: " + funcionLibre + " | Butaca: " + new Butaca(2, 1),
                        "Error inesperado: " + e.getMessage());
            }
        } else {
            registrarAviso(informeIncidencias, "Pruebas de reserva en funcionLibre",
                    "funcionLibre = null",
                    "Se omitieron reservas en funcionLibre porque la funcion no se creo.");
        }

        // Reserva en otra funcion con misma butaca
        if (funcionServicio.listarTodos().size() > 1) {
            Funcion otraFuncion = funcionServicio.listarTodos().get(1);
            try {
                Reserva reservaOtraFuncion = reservaServicio.confirmarReserva(
                        cliente, otraFuncion, Map.of(new Butaca(2, 1), TipoEntrada.GENERAL));
                System.out.println("[OK] Misma ubicacion en otra funcion permitida: " + reservaOtraFuncion.getCodigoReserva());
            } catch (NegocioException e) {
                registrarAviso(informeIncidencias, "Reserva en otra funcion",
                        "Cliente: " + cliente + " | Funcion: " + otraFuncion + " | Butaca: " + new Butaca(2, 1),
                        "Rechazada por regla de negocio: " + e.getMessage());
            } catch (Exception e) {
                registrarAviso(informeIncidencias, "Reserva en otra funcion",
                        "Cliente: " + cliente + " | Funcion: " + otraFuncion,
                        "Error inesperado: " + e.getMessage());
            }
        }

        // Intento de reservar funcion ya iniciada
        LocalDateTime horarioPasado = LocalDateTime.now().minusHours(2);
        try {
            Funcion funcionPasada = new Funcion(p1, sala1, horarioPasado, 4000);
            cine.getFunciones().agregar(funcionPasada);
            reservaServicio.confirmarReserva(cliente, funcionPasada, Map.of(new Butaca(1, 1), TipoEntrada.GENERAL));
            registrarAviso(informeIncidencias, "Validacion funcion iniciada",
                    "Sala: " + sala1 + " | Horario: " + horarioPasado,
                    "Se permitio reservar una funcion ya iniciada cuando debia rechazarse.");
        } catch (NegocioException e) {
            System.out.println("[OK] Rechazo funcion iniciada: " + e.getMessage());
            registrarAviso(informeIncidencias, "Intento en funcion iniciada",
                    "Sala: " + sala1 + " | Horario: " + horarioPasado,
                    "Rechazado por regla de negocio: " + e.getMessage());
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Intento en funcion iniciada",
                    "Sala: " + sala1 + " | Horario: " + horarioPasado,
                    "Error inesperado: " + e.getMessage());
        }

        System.out.println("\n=== 4. CANCELACION Y LIBERACION DE BUTACAS ===");
        if (reservaCreada != null && funcionLibre != null) {
            try {
                System.out.println("Ocupadas antes de cancelar en " + funcionLibre + ": "
                        + reservaServicio.butacasOcupadas(funcionLibre));
                reservaServicio.cancelarReserva(reservaCreada.getCodigoReserva());
                System.out.println("Estado tras cancelar: " + reservaCreada.getEstado());
                System.out.println("Ocupadas despues de cancelar: "
                        + reservaServicio.butacasOcupadas(funcionLibre));
            } catch (NegocioException e) {
                registrarAviso(informeIncidencias, "Cancelacion de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "No se pudo cancelar: " + e.getMessage());
            } catch (Exception e) {
                registrarAviso(informeIncidencias, "Cancelacion de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Error inesperado: " + e.getMessage());
            }

            // Intento de cancelar dos veces
            try {
                reservaServicio.cancelarReserva(reservaCreada.getCodigoReserva());
                registrarAviso(informeIncidencias, "Validacion doble cancelacion",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Se permitio cancelar la misma reserva dos veces.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo doble cancelacion: " + e.getMessage());
                registrarAviso(informeIncidencias, "Intento de doble cancelacion",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Rechazado por regla de negocio: " + e.getMessage());
            } catch (Exception e) {
                registrarAviso(informeIncidencias, "Intento de doble cancelacion",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Error inesperado: " + e.getMessage());
            }
        }

        System.out.println("\n=== 5. PERSISTENCIA (GUARDAR, REINICIAR Y RECUPERAR) ===");
        Cine cineRecuperado = null;
        try {
            archivoCine.guardar(cine);
            System.out.println("[OK] Guardado en: " + archivoCine.getRutaAbsoluta());

            cineRecuperado = archivoCine.cargar();
            ReservaServicio reservasRecuperadas = new ReservaServicio(cineRecuperado);
            System.out.println("Reservas recuperadas tras reiniciar: " + cineRecuperado.getReservas().cantidad());

            if (reservaCreada != null) {
                Reserva rRecuperada = reservasRecuperadas.buscarPorCodigo(reservaCreada.getCodigoReserva());
                System.out.println("Reserva " + reservaCreada.getCodigoReserva() + " recuperada con estado: "
                        + (rRecuperada != null ? rRecuperada.getEstado() : "NO ENCONTRADA"));
            }
        } catch (PersistenciaException e) {
            registrarAviso(informeIncidencias, "Persistencia de datos",
                    "Archivo: " + archivoCine.getRutaAbsoluta(),
                    "Error de persistencia: " + e.getMessage());
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Persistencia de datos",
                    "Archivo: " + archivoCine.getRutaAbsoluta(),
                    "Error inesperado en persistencia: " + e.getMessage());
        }

        System.out.println("\n=== 6. EXPORTACION A CSV ===");
        Cine origenExportacion = (cineRecuperado != null) ? cineRecuperado : cine;
        try {
            exportador.exportar(origenExportacion.getReservas().listar(), csvPrueba);
            List<String> lineasCsv = exportador.leerLineas(csvPrueba);
            System.out.println("[OK] Exportado a: " + csvPrueba.toAbsolutePath());
            for (String linea : lineasCsv) {
                System.out.println("  " + linea);
            }
        } catch (PersistenciaException e) {
            registrarAviso(informeIncidencias, "Exportacion CSV",
                    "Archivo CSV: " + csvPrueba.toAbsolutePath(),
                    "Error de persistencia al exportar: " + e.getMessage());
        } catch (Exception e) {
            registrarAviso(informeIncidencias, "Exportacion CSV",
                    "Archivo CSV: " + csvPrueba.toAbsolutePath(),
                    "Error inesperado al exportar: " + e.getMessage());
        }

        imprimirInforme(informeIncidencias);
    }

    private static void registrarAviso(List<String> informe, String contexto, String datos, String motivo) {
        String aviso = "Contexto: " + contexto
                + " | Datos: " + datos
                + " | Motivo: " + motivo;
        informe.add(aviso);
    }

    private static void imprimirInforme(List<String> informe) {
        System.out.println("\n==========================================");
        System.out.println("       INFORME DE AVISOS E INCIDENCIAS");
        System.out.println("==========================================");
        if (informe.isEmpty()) {
            System.out.println("No se registraron avisos ni errores.");
        } else {
            System.out.println("Total de registros en informe: " + informe.size());
            for (int i = 0; i < informe.size(); i++) {
                System.out.println((i + 1) + ". " + informe.get(i));
            }
        }
        System.out.println("==========================================");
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
