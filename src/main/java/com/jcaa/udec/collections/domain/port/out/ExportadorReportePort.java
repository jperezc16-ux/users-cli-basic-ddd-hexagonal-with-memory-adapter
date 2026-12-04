package com.jcaa.udec.collections.domain.port.out;

import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;

import java.nio.file.Path;

/**
 * Contrato comun del patron Strategy: cada formato de exportacion lo implementa.
 */
public interface ExportadorReportePort {

    String formato();

    Path exportar(ResultadoConsulta resultado, Path directorio);
}