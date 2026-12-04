package com.jcaa.udec.collections.application.service;

import com.jcaa.udec.collections.application.service.ports.in.ConsultasCampeonatoUseCase;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.port.out.ConsultasCampeonatoPort;

import java.time.LocalDate;

public class ConsultasCampeonatoService implements ConsultasCampeonatoUseCase {

    private final ConsultasCampeonatoPort puerto;

    public ConsultasCampeonatoService(ConsultasCampeonatoPort puerto) {
        this.puerto = puerto;
    }

    @Override
    public ResultadoConsulta jugadoresDeEquipo(String nombreEquipo) {
        exigirTexto(nombreEquipo, "El nombre del equipo");
        return puerto.jugadoresDeEquipo(nombreEquipo.trim());
    }

    @Override
    public ResultadoConsulta partidosDeJornada(int jornada) {
        exigirPositivo(jornada, "La jornada");
        return puerto.partidosDeJornada(jornada);
    }

    @Override
    public ResultadoConsulta maximosGoleadores(int limite) {
        exigirPositivo(limite, "La cantidad de goleadores");
        return puerto.maximosGoleadores(limite);
    }

    @Override
    public ResultadoConsulta partidosEnEstadio(String nombreEstadio, LocalDate desde, LocalDate hasta) {
        exigirTexto(nombreEstadio, "El nombre del estadio");
        if (desde == null || hasta == null || desde.isAfter(hasta)) {
            throw new IllegalArgumentException("La fecha inicial debe ser anterior o igual a la final.");
        }
        return puerto.partidosEnEstadio(nombreEstadio.trim(), desde, hasta);
    }

    @Override
    public ResultadoConsulta golesPorEquipo() {
        return puerto.golesPorEquipo();
    }

    @Override
    public ResultadoConsulta clasificacionEquipos() {
        return puerto.clasificacionEquipos();
    }

    @Override
    public ResultadoConsulta enfrentamientosPrevios(String primerEquipo, String segundoEquipo) {
        exigirTexto(primerEquipo, "El nombre del primer equipo");
        exigirTexto(segundoEquipo, "El nombre del segundo equipo");
        return puerto.enfrentamientosPrevios(primerEquipo.trim(), segundoEquipo.trim());
    }

    private static void exigirTexto(String valor, String campo) {
        if (valor == null || valor.isBlank()) {
            throw new IllegalArgumentException(campo + " no puede estar vacio.");
        }
    }

    private static void exigirPositivo(int valor, String campo) {
        if (valor <= 0) {
            throw new IllegalArgumentException(campo + " debe ser mayor que cero.");
        }
    }
}