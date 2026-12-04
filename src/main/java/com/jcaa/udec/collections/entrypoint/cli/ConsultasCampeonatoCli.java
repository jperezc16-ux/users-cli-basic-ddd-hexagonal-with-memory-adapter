package com.jcaa.udec.collections.entrypoint.cli;

import com.jcaa.udec.collections.application.service.ports.in.ConsultasCampeonatoUseCase;
import com.jcaa.udec.collections.application.service.ports.in.ExportarResultadoUseCase;
import com.jcaa.udec.collections.application.service.ports.in.NotificarReporteUseCase;
import com.jcaa.udec.collections.domain.core.exception.ConsultaFallidaException;
import com.jcaa.udec.collections.domain.core.exception.EmailSenderException;
import com.jcaa.udec.collections.domain.core.exception.ExportacionFallidaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

import java.nio.file.Path;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class ConsultasCampeonatoCli {

    private final ConsultasCampeonatoUseCase casoDeUso;
    private final Scanner entrada;
    private final ExportarResultadoUseCase exportarCasoDeUso;
    private final NotificarReporteUseCase notificarCasoDeUso;

    public ConsultasCampeonatoCli(ConsultasCampeonatoUseCase casoDeUso, ExportarResultadoUseCase exportarCasoDeUso, NotificarReporteUseCase notificarCasoDeUso, Scanner entrada) {
        this.casoDeUso = casoDeUso;
        this.exportarCasoDeUso = exportarCasoDeUso;
        this.notificarCasoDeUso = notificarCasoDeUso;
        this.entrada = entrada;
    }

    public void ejecutar() {
        boolean continuar = true;
        while (continuar) {
            mostrarMenu();
            String opcion = leerLinea();
            try {
                switch (opcion) {
                    case "1" -> mostrar(casoDeUso.jugadoresDeEquipo(pedirTexto("Nombre del equipo: ")));
                    case "2" -> mostrar(casoDeUso.partidosDeJornada(pedirEntero("Numero de jornada: ")));
                    case "3" -> mostrar(casoDeUso.maximosGoleadores(pedirEntero("Cuantos goleadores mostrar: ")));
                    case "4" -> mostrar(casoDeUso.partidosEnEstadio(pedirTexto("Nombre del estadio: "),
                            pedirFecha("Fecha inicial (aaaa-mm-dd): "), pedirFecha("Fecha final (aaaa-mm-dd): ")));
                    case "5" -> mostrar(casoDeUso.golesPorEquipo());
                    case "6" -> mostrar(casoDeUso.clasificacionEquipos());
                    case "7" -> mostrar(casoDeUso.enfrentamientosPrevios(pedirTexto("Primer equipo: "), pedirTexto("Segundo equipo: ")));
                    case "8" -> continuar = false;
                    default -> System.out.printf("Opcion [%s] invalida%n", opcion);
                }
            } catch (ConsultaFallidaException | IllegalArgumentException excepcion) {
                System.out.println("ERROR: " + excepcion.getMessage());
            }
        }
    }

    private void mostrarMenu() {
        System.out.println();
        System.out.println("** CONSULTAS DEL CAMPEONATO **");
        System.out.println("- - - - - - - - - ");
        System.out.println("1 - Jugadores de un equipo");
        System.out.println("2 - Partidos de una jornada");
        System.out.println("3 - Maximos goleadores");
        System.out.println("4 - Partidos en un estadio por rango de fechas");
        System.out.println("5 - Goles a favor por equipo");
        System.out.println("6 - Clasificacion de los equipos");
        System.out.println("7 - Enfrentamientos previos entre dos equipos");
        System.out.println("8 - Volver");
        System.out.print("Ingrese el numero de la opcion: ");
    }

    private void mostrar(ResultadoConsulta resultado) {
        System.out.println();
        System.out.println("== " + resultado.nombreConsulta() + " ==");
        if (resultado.filas().isEmpty()) {
            System.out.println("Sin resultados.");
            return;
        }
        int columnas = resultado.columnas().size();
        int[] anchos = new int[columnas];
        for (int i = 0; i < columnas; i++) {
            anchos[i] = resultado.columnas().get(i).length();
        }
        for (List<Object> fila : resultado.filas()) {
            for (int i = 0; i < columnas; i++) {
                anchos[i] = Math.max(anchos[i], texto(fila.get(i)).length());
            }
        }
        imprimirFila(resultado.columnas(), anchos);
        StringBuilder separador = new StringBuilder();
        for (int i = 0; i < columnas; i++) {
            separador.append("-".repeat(anchos[i]));
            if (i < columnas - 1) {
                separador.append("-+-");
            }
        }
        System.out.println(separador);
        for (List<Object> fila : resultado.filas()) {
            imprimirFila(fila, anchos);
        }
        System.out.println(resultado.cantidadRegistros() + " registro(s)");
        ofrecerExportar(resultado);
    }

    private void ofrecerExportar(ResultadoConsulta resultado) {
        List<String> formatos = exportarCasoDeUso.formatosDisponibles();
        if (formatos.isEmpty()) {
            return;
        }
        System.out.println();
        System.out.println("Exportar este resultado:");
        for (int i = 0; i < formatos.size(); i++) {
            System.out.println((i + 1) + " - " + formatos.get(i));
        }
        System.out.println("0 - No exportar");
        System.out.print("Ingrese el numero de la opcion: ");
        int indice;
        try {
            indice = Integer.parseInt(leerLinea());
        } catch (NumberFormatException excepcion) {
            System.out.println("Opcion invalida, no se exporto.");
            return;
        }
        if (indice < 1 || indice > formatos.size()) {
            return;
        }
        try {
            Path archivo = exportarCasoDeUso.exportar(resultado, formatos.get(indice - 1));
            System.out.println("Exportacion: exitosa. Archivo: " + archivo.toAbsolutePath());
            ofrecerNotificar(resultado, formatos.get(indice - 1));
        } catch (ExportacionFallidaException excepcion) {
            System.out.println("Exportacion: fallida. " + excepcion.getMessage());
        }
    }

    private void ofrecerNotificar(ResultadoConsulta resultado, String formato) {
        System.out.println();
        System.out.println("Notificar por correo la generacion de este reporte:");
        System.out.println("1 - Enviar notificacion");
        System.out.println("0 - No enviar");
        System.out.print("Ingrese el numero de la opcion: ");
        if (!"1".equals(leerLinea())) {
            return;
        }
        try {
            String destinatario = notificarCasoDeUso.notificar(
                    resultado.nombreConsulta(), formato, resultado.cantidadRegistros());
            System.out.println("Notificacion: enviada a " + destinatario + ".");
        } catch (EmailSenderException excepcion) {
            System.out.println("Notificacion: fallida. " + excepcion.getMessage());
            System.out.println("El archivo exportado se conserva en la carpeta reports.");
        }
    }

    private void imprimirFila(List<?> valores, int[] anchos) {
        StringBuilder linea = new StringBuilder();
        for (int i = 0; i < anchos.length; i++) {
            linea.append(String.format("%-" + anchos[i] + "s", texto(valores.get(i))));
            if (i < anchos.length - 1) {
                linea.append(" | ");
            }
        }
        System.out.println(linea);
    }

    private static String texto(Object valor) {
        return valor == null ? "" : String.valueOf(valor);
    }

    private String leerLinea() {
        return entrada.nextLine().replace("\ufeff", "").trim();
    }

    private String pedirTexto(String solicitud) {
        while (true) {
            System.out.print(solicitud);
            String valor = leerLinea();
            if (!valor.isBlank()) {
                return valor;
            }
            System.out.println("El valor no puede estar vacio.");
        }
    }

    private int pedirEntero(String solicitud) {
        while (true) {
            System.out.print(solicitud);
            try {
                return Integer.parseInt(leerLinea());
            } catch (NumberFormatException excepcion) {
                System.out.println("Debe ingresar un numero entero.");
            }
        }
    }

    private LocalDate pedirFecha(String solicitud) {
        while (true) {
            System.out.print(solicitud);
            try {
                return LocalDate.parse(leerLinea());
            } catch (DateTimeParseException excepcion) {
                System.out.println("Fecha invalida. Use el formato aaaa-mm-dd, por ejemplo 2026-03-01.");
            }
        }
    }
}