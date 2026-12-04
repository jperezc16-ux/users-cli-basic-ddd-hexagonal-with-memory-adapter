package com.jcaa.udec.collections.domain.port.out;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

import java.time.LocalDate;

public interface ConsultasCampeonatoPort {

    ResultadoConsulta jugadoresDeEquipo(String nombreEquipo);

    ResultadoConsulta partidosDeJornada(int jornada);

    ResultadoConsulta maximosGoleadores(int limite);

    ResultadoConsulta partidosEnEstadio(String nombreEstadio, LocalDate desde, LocalDate hasta);

    ResultadoConsulta golesPorEquipo();

    ResultadoConsulta clasificacionEquipos();

    ResultadoConsulta enfrentamientosPrevios(String primerEquipo, String segundoEquipo);
}