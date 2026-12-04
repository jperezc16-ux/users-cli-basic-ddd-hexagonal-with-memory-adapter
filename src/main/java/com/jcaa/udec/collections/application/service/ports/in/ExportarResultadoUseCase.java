package com.jcaa.udec.collections.application.service.ports.in;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

import java.nio.file.Path;
import java.util.List;

public interface ExportarResultadoUseCase {

    List<String> formatosDisponibles();

    Path exportar(ResultadoConsulta resultado, String formato);
}