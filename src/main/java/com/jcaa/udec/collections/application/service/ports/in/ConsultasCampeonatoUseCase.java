package com.jcaa.udec.collections.application.service.ports.in;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

import java.time.LocalDate;

public interface ConsultasCampeonatoUseCase {

    ResultadoConsulta jugadoresDeEquipo(String nombreEquipo);

    ResultadoConsulta partidosDeJornada(int jornada);

    ResultadoConsulta maximosGoleadores(int limite);

    ResultadoConsulta partidosEnEstadio(String nombreEstadio, LocalDate desde, LocalDate hasta);

    ResultadoConsulta golesPorEquipo();

    ResultadoConsulta clasificacionEquipos();

    ResultadoConsulta enfrentamientosPrevios(String primerEquipo, String segundoEquipo);
}