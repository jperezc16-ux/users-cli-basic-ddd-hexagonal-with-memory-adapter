package com.jcaa.udec.collections.adapter.export;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.udec.collections.domain.core.exception.ExportacionFallidaException;
import com.jcaa.udec.collections.domain.core.model.ResultadoConsulta;
import com.jcaa.udec.collections.domain.port.out.ExportadorReportePort;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ExportadorJson implements ExportadorReportePort {

    private final ObjectMapper mapeador = new ObjectMapper();

    @Override
    public String formato() {
        return "JSON";
    }

    @Override
    public Path exportar(ResultadoConsulta resultado, Path directorio) {
        Map<String, Object> documento = new LinkedHashMap<>();
        documento.put("consulta", resultado.nombreConsulta());
        documento.put("fechaGeneracion", LocalDateTime.now().toString());
        documento.put("totalRegistros", resultado.cantidadRegistros());
        documento.put("columnas", resultado.columnas());
        List<Map<String, Object>> registros = new ArrayList<>();
        for (List<Object> fila : resultado.filas()) {
            Map<String, Object> registro = new LinkedHashMap<>();
            for (int i = 0; i < resultado.columnas().size(); i++) {
                registro.put(resultado.columnas().get(i), convertir(fila.get(i)));
            }
            registros.add(registro);
        }
        documento.put("registros", registros);

        Path destino = directorio.resolve(NombresArchivo.para(resultado.nombreConsulta(), "json"));
        try {
            mapeador.writerWithDefaultPrettyPrinter().writeValue(destino.toFile(), documento);
        } catch (IOException excepcion) {
            throw new ExportacionFallidaException(
                    "No se pudo escribir el archivo JSON: " + excepcion.getMessage(), excepcion);
        }
        return destino;
    }

    private static Object convertir(Object valor) {
        if (valor == null || valor instanceof Number || valor instanceof Boolean) {
            return valor;
        }
        return String.valueOf(valor);
    }
}