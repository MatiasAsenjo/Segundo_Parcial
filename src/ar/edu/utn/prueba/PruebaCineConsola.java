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
        
        List<String> registradosOk = new ArrayList<>();
        List<String> noRegistrados = new ArrayList<>();

        // Limpia archivos previos de prueba para arrancar en un estado conocido
        try {
            Files.deleteIfExists(archivoPrueba);
            Files.deleteIfExists(csvPrueba);
            registrarExito(registradosOk, "Limpieza inicial",
                    "Archivos: " + archivoPrueba + " / " + csvPrueba,
                    "Archivos previos eliminados o inexistentes.");
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Limpieza inicial",
                    "Archivos: " + archivoPrueba + " / " + csvPrueba,
                    "No se pudieron eliminar archivos previos: " + e.getMessage());
        }

        System.out.println("=== 1. CARGA INICIAL (DatosPrueba) ===");
        Cine cine = new Cine();
        try {
            DatosPrueba.cargarDatos(cine);
            System.out.println("Peliculas: " + cine.getPeliculas().cantidad());
            System.out.println("Salas: " + cine.getSalas().cantidad());
            System.out.println("Funciones: " + cine.getFunciones().cantidad());
            System.out.println("Reservas iniciales: " + cine.getReservas().cantidad());
            registrarExito(registradosOk, "Carga inicial de datos",
                    "Peliculas=" + cine.getPeliculas().cantidad()
                    + ", Salas=" + cine.getSalas().cantidad()
                    + ", Funciones=" + cine.getFunciones().cantidad()
                    + ", Reservas=" + cine.getReservas().cantidad(),
                    "Datos iniciales cargados correctamente.");
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Carga inicial de datos",
                    "DatosPrueba",
                    "No se pudieron cargar los datos iniciales: " + e.getMessage());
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
        } else {
            registrarFallo(noRegistrados, "Seleccion de sala",
                    "Lista de salas vacia",
                    "No hay salas disponibles para probar funciones.");
        }

        if (!peliculaServicio.listarActivas().isEmpty()) {
            p1 = peliculaServicio.listarActivas().get(0);
        } else {
            registrarFallo(noRegistrados, "Seleccion de pelicula",
                    "Lista de peliculas activas vacia",
                    "No hay peliculas activas disponibles para probar funciones.");
        }

        LocalDate manana = LocalDate.now().plusDays(1);
        LocalDateTime horarioSuperpuesto = manana.atTime(LocalTime.of(19, 0));

        // Intento de crear funcion en horario y sala ya ocupados
        try {
            Funcion funcionSuperpuesta = funcionServicio.crearFuncion(p1, sala1, horarioSuperpuesto);
            System.out.println("[AVISO] Se creo funcion superpuesta: " + funcionSuperpuesta);
            registrarExito(registradosOk, "Registro de funcion superpuesta",
                    "Funcion: " + funcionSuperpuesta + " | Sala: " + sala1 + " | Horario: " + horarioSuperpuesto,
                    "Se registro la funcion (revisar si debia bloquearse por superposicion).");
        } catch (NegocioException e) {
            System.out.println("[OK] Rechazo superposicion: " + e.getMessage());
            registrarFallo(noRegistrados, "Registro de funcion (superposicion)",
                    "Pelicula: " + p1 + " | Sala: " + sala1 + " | Horario: " + horarioSuperpuesto,
                    "No se pudo registrar por conflicto de horario/sala: " + e.getMessage());
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Registro de funcion (superposicion)",
                    "Pelicula: " + p1 + " | Sala: " + sala1 + " | Horario: " + horarioSuperpuesto,
                    "Error inesperado al intentar registrar: " + e.getMessage());
        }

        // Creacion de funcion en horario libre
        Funcion funcionLibre = null;
        LocalDateTime horarioLibre = manana.atTime(LocalTime.of(14, 0));
        try {
            funcionLibre = funcionServicio.crearFuncion(p1, sala1, horarioLibre);
            System.out.println("[OK] Funcion creada: " + funcionLibre);
            registrarExito(registradosOk, "Registro de funcion",
                    "Funcion: " + funcionLibre + " | Sala: " + sala1 + " | Horario: " + horarioLibre,
                    "Funcion registrada correctamente en horario disponible.");
        } catch (NegocioException e) {
            registrarFallo(noRegistrados, "Registro de funcion",
                    "Pelicula: " + p1 + " | Sala: " + sala1 + " | Horario: " + horarioLibre,
                    "No se pudo registrar la funcion: " + e.getMessage());
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Registro de funcion",
                    "Pelicula: " + p1 + " | Sala: " + sala1 + " | Horario: " + horarioLibre,
                    "Error inesperado al registrar la funcion: " + e.getMessage());
        }

        System.out.println("\n=== 3. REGLAS DE NEGOCIO: RESERVAS Y POLIMORFISMO ===");
        Cliente cliente = new Cliente("Valentina Gomez", "33444555");
        Map<Butaca, TipoEntrada> seleccion = new LinkedHashMap<>();
        seleccion.put(new Butaca(2, 1), TipoEntrada.GENERAL);
        seleccion.put(new Butaca(2, 2), TipoEntrada.ESTUDIANTE);

        Reserva reservaCreada = null;
        if (funcionLibre != null) {
            try {
                
                double estimado = reservaServicio.calcularValorFinal(seleccion);
                reservaCreada = reservaServicio.confirmarReserva(cliente, funcionLibre, seleccion);
                
                imprimirComprobante(reservaCreada, estimado);
                registrarExito(registradosOk, "Registro de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva()
                        + " | Cliente: " + cliente
                        + " | Funcion: " + funcionLibre
                        + " | Butacas: " + seleccion.keySet()
                        + " | Total: $" + reservaCreada.getPrecioTotal(),
                        "Reserva confirmada y registrada.");
            } catch (NegocioException e) {
                registrarFallo(noRegistrados, "Registro de reserva",
                        "Cliente: " + cliente + " | Funcion: " + funcionLibre + " | Butacas: " + seleccion.keySet(),
                        "No se pudo registrar la reserva: " + e.getMessage());
            } catch (Exception e) {
                registrarFallo(noRegistrados, "Registro de reserva",
                        "Cliente: " + cliente + " | Funcion: " + funcionLibre + " | Butacas: " + seleccion.keySet(),
                        "Error inesperado al registrar la reserva: " + e.getMessage());
            }

            // Intento de reservar butaca ya ocupada en la misma funcion
            Map<Butaca, TipoEntrada> repetida = new LinkedHashMap<>();
            repetida.put(new Butaca(2, 1), TipoEntrada.GENERAL);
            Cliente otroCliente = new Cliente("Otro Cliente", "31222333");
            try {
                Reserva reservaRepetida = reservaServicio.confirmarReserva(otroCliente, funcionLibre, repetida);
                registrarExito(registradosOk, "Registro de reserva en butaca ocupada",
                        "Codigo: " + reservaRepetida.getCodigoReserva()
                        + " | Cliente: " + otroCliente
                        + " | Funcion: " + funcionLibre
                        + " | Butaca: " + new Butaca(2, 1),
                        "Se registro la reserva sobre una butaca ya tomada.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo butaca ocupada: " + e.getMessage());
                registrarFallo(noRegistrados, "Registro de reserva (butaca ocupada)",
                        "Cliente: " + otroCliente + " | Funcion: " + funcionLibre + " | Butaca: " + new Butaca(2, 1),
                        "No se pudo registrar porque la butaca ya estaba ocupada: " + e.getMessage());
            } catch (Exception e) {
                registrarFallo(noRegistrados, "Registro de reserva (butaca ocupada)",
                        "Cliente: " + otroCliente + " | Funcion: " + funcionLibre + " | Butaca: " + new Butaca(2, 1),
                        "Error inesperado al intentar reservar: " + e.getMessage());
            }
        } else {
            registrarFallo(noRegistrados, "Pruebas de reserva en funcionLibre",
                    "funcionLibre = null",
                    "No se pudieron probar reservas en funcionLibre porque la funcion no se registro.");
        }

        // Reserva en otra funcion con la misma ubicacion de butaca
        if (funcionServicio.listarTodos().size() > 1) {
            Funcion otraFuncion = funcionServicio.listarTodos().get(1);
            try {
                Reserva reservaOtraFuncion = reservaServicio.confirmarReserva(
                        cliente, otraFuncion, Map.of(new Butaca(2, 1), TipoEntrada.GENERAL));
                System.out.println("[OK] Misma ubicacion en otra funcion permitida: " + reservaOtraFuncion.getCodigoReserva());
                registrarExito(registradosOk, "Registro de reserva en otra funcion",
                        "Codigo: " + reservaOtraFuncion.getCodigoReserva()
                        + " | Cliente: " + cliente
                        + " | Funcion: " + otraFuncion
                        + " | Butaca: " + new Butaca(2, 1),
                        "Reserva registrada en otra funcion distinta.");
            } catch (NegocioException e) {
                registrarFallo(noRegistrados, "Registro de reserva en otra funcion",
                        "Cliente: " + cliente + " | Funcion: " + otraFuncion + " | Butaca: " + new Butaca(2, 1),
                        "No se pudo registrar la reserva: " + e.getMessage());
            } catch (Exception e) {
                registrarFallo(noRegistrados, "Registro de reserva en otra funcion",
                        "Cliente: " + cliente + " | Funcion: " + otraFuncion + " | Butaca: " + new Butaca(2, 1),
                        "Error inesperado al registrar la reserva: " + e.getMessage());
            }
        }

        // Intento de reservar en una funcion ya iniciada
        LocalDateTime horarioPasado = LocalDateTime.now().minusHours(2);
        try {
            Funcion funcionPasada = new Funcion(p1, sala1, horarioPasado);
            cine.getFunciones().agregar(funcionPasada);
            Reserva reservaPasada = reservaServicio.confirmarReserva(
                    cliente, funcionPasada, Map.of(new Butaca(1, 1), TipoEntrada.GENERAL));
            registrarExito(registradosOk, "Registro de reserva en funcion iniciada",
                    "Codigo: " + reservaPasada.getCodigoReserva()
                    + " | Sala: " + sala1
                    + " | Horario: " + horarioPasado,
                    "Se registro la reserva en una funcion ya iniciada.");
        } catch (NegocioException e) {
            System.out.println("[OK] Rechazo funcion iniciada: " + e.getMessage());
            registrarFallo(noRegistrados, "Registro de reserva (funcion iniciada)",
                    "Cliente: " + cliente + " | Sala: " + sala1 + " | Horario: " + horarioPasado + " | Butaca: " + new Butaca(1, 1),
                    "No se pudo registrar porque la funcion ya estaba iniciada: " + e.getMessage());
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Registro de reserva (funcion iniciada)",
                    "Cliente: " + cliente + " | Sala: " + sala1 + " | Horario: " + horarioPasado,
                    "Error inesperado al intentar reservar: " + e.getMessage());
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
                registrarExito(registradosOk, "Cancelacion de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva()
                        + " | Estado actual: " + reservaCreada.getEstado()
                        + " | Funcion: " + funcionLibre,
                        "Reserva cancelada y butacas liberadas.");
            } catch (NegocioException e) {
                registrarFallo(noRegistrados, "Cancelacion de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "No se pudo cancelar la reserva: " + e.getMessage());
            } catch (Exception e) {
                registrarFallo(noRegistrados, "Cancelacion de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Error inesperado al cancelar: " + e.getMessage());
            }

            // Intento de cancelar una reserva ya cancelada
            try {
                reservaServicio.cancelarReserva(reservaCreada.getCodigoReserva());
                registrarExito(registradosOk, "Segunda cancelacion de reserva",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Se ejecuto una segunda cancelacion sobre la misma reserva.");
            } catch (NegocioException e) {
                System.out.println("[OK] Rechazo doble cancelacion: " + e.getMessage());
                registrarFallo(noRegistrados, "Cancelacion de reserva (ya cancelada)",
                        "Codigo: " + reservaCreada.getCodigoReserva() + " | Estado: " + reservaCreada.getEstado(),
                        "No se pudo cancelar nuevamente: " + e.getMessage());
            } catch (Exception e) {
                registrarFallo(noRegistrados, "Cancelacion de reserva (ya cancelada)",
                        "Codigo: " + reservaCreada.getCodigoReserva(),
                        "Error inesperado al intentar cancelar: " + e.getMessage());
            }
        }

        System.out.println("\n=== 5. PERSISTENCIA (GUARDAR, REINICIAR Y RECUPERAR) ===");
        Cine cineRecuperado = null;
        try {
            archivoCine.guardar(cine);
            System.out.println("[OK] Guardado en: " + archivoCine.getRutaAbsoluta());
            registrarExito(registradosOk, "Guardado binario de cine",
                    "Archivo: " + archivoCine.getRutaAbsoluta(),
                    "Estado guardado en disco correctamente.");

            cineRecuperado = archivoCine.cargar();
            ReservaServicio reservasRecuperadas = new ReservaServicio(cineRecuperado);
            System.out.println("Reservas recuperadas tras reiniciar: " + cineRecuperado.getReservas().cantidad());
            registrarExito(registradosOk, "Recuperacion de datos desde archivo",
                    "Archivo: " + archivoCine.getRutaAbsoluta()
                    + " | Reservas recuperadas: " + cineRecuperado.getReservas().cantidad(),
                    "Datos cargados desde el archivo binario.");

            if (reservaCreada != null) {
                Reserva rRecuperada = reservasRecuperadas.buscarPorCodigo(reservaCreada.getCodigoReserva());
                if (rRecuperada != null) {
                    System.out.println("Reserva " + reservaCreada.getCodigoReserva()
                            + " recuperada con estado: " + rRecuperada.getEstado());
                    registrarExito(registradosOk, "Busqueda de reserva recuperada",
                            "Codigo: " + reservaCreada.getCodigoReserva() + " | Estado: " + rRecuperada.getEstado(),
                            "Reserva encontrada tras recargar.");
                } else {
                    System.out.println("Reserva " + reservaCreada.getCodigoReserva() + " -> NO ENCONTRADA");
                    registrarFallo(noRegistrados, "Busqueda de reserva recuperada",
                            "Codigo: " + reservaCreada.getCodigoReserva(),
                            "No se encontro la reserva en el estado recuperado.");
                }
            }
        } catch (PersistenciaException e) {
            registrarFallo(noRegistrados, "Persistencia de datos",
                    "Archivo: " + archivoCine.getRutaAbsoluta(),
                    "Fallo de persistencia: " + e.getMessage());
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Persistencia de datos",
                    "Archivo: " + archivoCine.getRutaAbsoluta(),
                    "Error inesperado en persistencia: " + e.getMessage());
        }

        System.out.println("\n=== 6. EXPORTACION A CSV ===");
        Cine origenExportacion;
        if (cineRecuperado != null) {
            origenExportacion = cineRecuperado;
        } else {
            origenExportacion = cine;
        }

        try {
            exportador.exportar(origenExportacion.getReservas().listar(), csvPrueba);
            List<String> lineasCsv = exportador.leerLineas(csvPrueba);
            System.out.println("[OK] Exportado a: " + csvPrueba.toAbsolutePath());
            for (String linea : lineasCsv) {
                System.out.println("  " + linea);
            }
            registrarExito(registradosOk, "Exportacion a CSV",
                    "Archivo CSV: " + csvPrueba.toAbsolutePath() + " | Filas leidas: " + lineasCsv.size(),
                    "Reservas exportadas y verificadas en CSV.");
        } catch (PersistenciaException e) {
            registrarFallo(noRegistrados, "Exportacion a CSV",
                    "Archivo CSV: " + csvPrueba.toAbsolutePath(),
                    "No se pudo exportar el CSV: " + e.getMessage());
        } catch (Exception e) {
            registrarFallo(noRegistrados, "Exportacion a CSV",
                    "Archivo CSV: " + csvPrueba.toAbsolutePath(),
                    "Error inesperado al exportar el CSV: " + e.getMessage());
        }
        
        
        imprimirInformeCompleto(registradosOk, noRegistrados);
    }
    
    
    //metodos de uso interno de la clase
    private static void registrarExito(List<String> listaOk, String contexto, String datos, String detalle) {
        String entrada = "Operacion: " + contexto
                + " | Datos: " + datos
                + " | Detalle: " + detalle;
        listaOk.add(entrada);
    }

    
    private static void registrarFallo(List<String> listaFallos, String contexto, String datos, String motivo) {
        String entrada = "Operacion: " + contexto
                + " | Datos: " + datos
                + " | Motivo: " + motivo;
        listaFallos.add(entrada);
    }

    
    private static void imprimirInformeCompleto(List<String> listaOk, List<String> listaFallos) {
        System.out.println("\n==========================================================");
        System.out.println("              INFORME GENERAL DE RESULTADOS");
        System.out.println("==========================================================");

        System.out.println("\n--- SI SE PUDIERON REGISTRAR / REALIZAR (" + listaOk.size() + ") ---");
        if (listaOk.isEmpty()) {
            System.out.println("Ningun elemento o accion se registro como exitoso.");
        } else {
            for (int i = 0; i < listaOk.size(); i++) {
                System.out.println((i + 1) + ". " + listaOk.get(i));
            }
        }

        System.out.println("\n--- NO SE PUDIERON REGISTRAR / AVISOS (" + listaFallos.size() + ") ---");
        if (listaFallos.isEmpty()) {
            System.out.println("No hubo elementos rechazados ni errores.");
        } else {
            for (int i = 0; i < listaFallos.size(); i++) {
                System.out.println((i + 1) + ". " + listaFallos.get(i));
            }
        }

        System.out.println("\n==========================================================");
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
