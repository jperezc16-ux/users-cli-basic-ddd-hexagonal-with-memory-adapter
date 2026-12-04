package com.jcaa.udec.collections.domain.core.model;

import java.util.List;

public record ResultadoConsulta(String nombreConsulta, List<String> columnas, List<List<Object>> filas) {

    public ResultadoConsulta {
        columnas = List.copyOf(columnas);
        filas = List.copyOf(filas);
    }

    public int cantidadRegistros() {
        return filas.size();
    }
}