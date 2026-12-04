package com.jcaa.udec.collections.application.service;

import com.jcaa.udec.collections.application.service.ports.in.ExportarResultadoUseCase;
import com.jcaa.udec.collections.domain.core.exception.ExportacionFallidaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.port.out.ExportadorReportePort;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Contexto del patron Strategy: elige el exportador segun el formato pedido.
 */
public class ExportarResultadoService implements ExportarResultadoUseCase {

    private final Map<String, ExportadorReportePort> exportadores = new LinkedHashMap<>();
    private final Path directorioSalida;

    public ExportarResultadoService(List<ExportadorReportePort> disponibles, Path directorioSalida) {
        for (ExportadorReportePort exportador : disponibles) {
            exportadores.put(exportador.formato().toUpperCase(), exportador);
        }
        this.directorioSalida = directorioSalida;
    }

    @Override
    public List<String> formatosDisponibles() {
        return List.copyOf(exportadores.keySet());
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, String formato) {
        ExportadorReportePort exportador = exportadores.get(formato == null ? "" : formato.toUpperCase());
        if (exportador == null) {
            throw new ExportacionFallidaException("Formato de exportacion no soportado: " + formato);
        }
        try {
            Files.createDirectories(directorioSalida);
        } catch (IOException excepcion) {
            throw new ExportacionFallidaException(
                    "No se pudo crear la carpeta de reportes: " + excepcion.getMessage(), excepcion);
        }
        return exportador.exportar(resultado, directorioSalida);
    }
}